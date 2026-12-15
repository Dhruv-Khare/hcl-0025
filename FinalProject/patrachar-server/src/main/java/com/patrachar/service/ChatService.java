package com.patrachar.service;

import com.patrachar.constant.AppConstants;
import com.patrachar.constant.SocketEvents;
import com.patrachar.dto.request.AddMembersRequest;
import com.patrachar.dto.request.NewGroupRequest;
import com.patrachar.dto.request.RemoveMemberRequest;
import com.patrachar.dto.request.RenameGroupRequest;
import com.patrachar.dto.response.ApiResponse;
import com.patrachar.dto.response.ChatDetailsDto;
import com.patrachar.dto.response.ChatDetailsResponse;
import com.patrachar.dto.response.ChatSummaryDto;
import com.patrachar.dto.response.MyChatsResponse;
import com.patrachar.dto.response.MyGroupsResponse;
import com.patrachar.dto.response.UserSummaryDto;
import com.patrachar.dto.socket.AlertPayload;
import com.patrachar.entity.Chat;
import com.patrachar.entity.User;
import com.patrachar.exception.BadRequestException;
import com.patrachar.exception.ForbiddenException;
import com.patrachar.exception.ResourceNotFoundException;
import com.patrachar.repository.ChatRepository;
import com.patrachar.repository.MessageAttachmentRepository;
import com.patrachar.repository.UserRepository;
import com.patrachar.websocket.SocketEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepository chatRepository;
    private final UserRepository userRepository;
    private final MessageAttachmentRepository messageAttachmentRepository;
    private final CloudinaryService cloudinaryService;
    private final SocketEventPublisher socketEventPublisher;

    @Transactional
    public ApiResponse createGroupChat(Long creatorId, NewGroupRequest request) {
        User creator = findUserOrThrow(creatorId);

        Set<Long> requestedMemberIds = new LinkedHashSet<>(request.getMembers());
        requestedMemberIds.remove(creatorId);

        if (requestedMemberIds.size() < AppConstants.MIN_GROUP_INVITED_MEMBERS) {
            throw new BadRequestException("Group chat must include at least 2 other members");
        }

        List<User> invitedUsers = userRepository.findAllById(requestedMemberIds);
        if (invitedUsers.size() != requestedMemberIds.size()) {
            throw new ResourceNotFoundException("One or more selected members were not found");
        }
        verifyAllAreFriends(creatorId, requestedMemberIds);

        Set<User> allMembers = new LinkedHashSet<>();
        allMembers.add(creator);
        allMembers.addAll(invitedUsers);

        if (allMembers.size() > AppConstants.MAX_GROUP_MEMBERS) {
            throw new BadRequestException("Group cannot exceed " + AppConstants.MAX_GROUP_MEMBERS + " members");
        }

        String groupName = request.getName().trim();
        Chat group = Chat.builder()
                .name(groupName)
                .groupChat(true)
                .creator(creator)
                .members(allMembers)
                .build();
        Chat savedGroup = chatRepository.save(group);

        List<Long> allMemberIds = extractMemberIds(savedGroup);
        socketEventPublisher.sendToUsers(
                allMemberIds,
                SocketEvents.QUEUE_SYSTEM_ALERT,
                new AlertPayload(savedGroup.getId(), "Welcome to " + groupName + " group chat")
        );
        socketEventPublisher.sendToUsers(allMemberIds, SocketEvents.QUEUE_REFETCH, Map.of());

        return ApiResponse.ok("Group Created");
    }

    @Transactional(readOnly = true)
    public MyChatsResponse getMyChats(Long currentUserId) {
        List<ChatSummaryDto> chats = chatRepository.findByMembersIdOrderByUpdatedAtDesc(currentUserId).stream()
                .map(chat -> toChatSummaryDto(chat, currentUserId))
                .toList();
        return new MyChatsResponse(true, chats);
    }

    @Transactional(readOnly = true)
    public MyGroupsResponse getMyCreatedGroups(Long creatorId) {
        List<ChatSummaryDto> groups = chatRepository.findByCreatorIdAndGroupChatTrue(creatorId).stream()
                .map(chat -> toChatSummaryDto(chat, creatorId))
                .toList();
        return new MyGroupsResponse(true, groups);
    }

    @Transactional
    public ApiResponse addMembers(Long currentUserId, AddMembersRequest request) {
        Chat chat = findChatWithMembersOrThrow(request.getChatId());
        verifyGroupCreator(chat, currentUserId, "You are not allowed to add members");

        Set<Long> uniqueNewIds = new LinkedHashSet<>(request.getMembers());
        List<User> usersToAdd = userRepository.findAllById(uniqueNewIds);
        if (usersToAdd.size() != uniqueNewIds.size()) {
            throw new ResourceNotFoundException("One or more users were not found");
        }

        List<User> actuallyAdded = usersToAdd.stream()
                .filter(user -> !chat.getMembers().contains(user))
                .toList();

        if (actuallyAdded.isEmpty()) {
            throw new BadRequestException("Selected users are already members of this group");
        }

        Set<Long> newMemberIds = actuallyAdded.stream().map(User::getId).collect(Collectors.toSet());
        verifyAllAreFriends(currentUserId, newMemberIds);

        if (chat.getMembers().size() + actuallyAdded.size() > AppConstants.MAX_GROUP_MEMBERS) {
            throw new BadRequestException("Group members limit reached (max " + AppConstants.MAX_GROUP_MEMBERS + ")");
        }

        chat.getMembers().addAll(actuallyAdded);
        chatRepository.save(chat);

        String addedNames = actuallyAdded.stream()
                .map(User::getName)
                .collect(Collectors.joining(", "));

        List<Long> allMemberIds = extractMemberIds(chat);
        socketEventPublisher.sendToUsers(
                allMemberIds,
                SocketEvents.QUEUE_SYSTEM_ALERT,
                new AlertPayload(chat.getId(), addedNames + " has been added to the group")
        );
        socketEventPublisher.sendToUsers(allMemberIds, SocketEvents.QUEUE_REFETCH, Map.of());

        return ApiResponse.ok("Members added successfully");
    }

    @Transactional
    public ApiResponse removeMember(Long currentUserId, RemoveMemberRequest request) {
        Chat chat = findChatWithMembersOrThrow(request.getChatId());
        verifyGroupCreator(chat, currentUserId, "You are not allowed to remove members");

        if (chat.getMembers().size() <= AppConstants.MIN_GROUP_MEMBERS_FOR_REMOVE) {
            throw new BadRequestException("Group must have at least 3 members");
        }

        if (request.getUserId().equals(currentUserId)) {
            throw new BadRequestException("Creator cannot remove themselves; use leave group instead");
        }

        User userToRemove = chat.getMembers().stream()
                .filter(member -> member.getId().equals(request.getUserId()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("User is not a member of this group"));

        chat.getMembers().remove(userToRemove);
        chatRepository.save(chat);

        List<Long> remainingMemberIds = extractMemberIds(chat);
        socketEventPublisher.sendToUsers(
                remainingMemberIds,
                SocketEvents.QUEUE_SYSTEM_ALERT,
                new AlertPayload(chat.getId(), userToRemove.getName() + " has been removed from the group")
        );

        List<Long> notifyRefetchIds = new ArrayList<>(remainingMemberIds);
        notifyRefetchIds.add(userToRemove.getId());
        socketEventPublisher.sendToUsers(notifyRefetchIds, SocketEvents.QUEUE_REFETCH, Map.of());

        return ApiResponse.ok("Member removed successfully");
    }

    @Transactional
    public ApiResponse leaveGroup(Long currentUserId, Long chatId) {
        Chat chat = findChatWithMembersOrThrow(chatId);
        if (!chat.isGroupChat()) {
            throw new BadRequestException("Cannot leave a 1-on-1 chat");
        }

        User departingUser = chat.getMembers().stream()
                .filter(member -> member.getId().equals(currentUserId))
                .findFirst()
                .orElseThrow(() -> new ForbiddenException("You are not a member of this group"));

        chat.getMembers().remove(departingUser);

        if (chat.getMembers().isEmpty()) {
            List<String> publicIds = messageAttachmentRepository.findPublicIdsByChatId(chatId);
            chatRepository.delete(chat);
            chatRepository.flush();
            cloudinaryService.deleteFiles(publicIds);
            socketEventPublisher.sendToUser(currentUserId, SocketEvents.QUEUE_REFETCH, Map.of());
            return ApiResponse.ok("Left and deleted empty group");
        }

        if (chat.getCreator() != null && chat.getCreator().getId().equals(currentUserId)) {
            List<User> remaining = new ArrayList<>(chat.getMembers());
            User newCreator = remaining.get(ThreadLocalRandom.current().nextInt(remaining.size()));
            chat.setCreator(newCreator);
        }

        chatRepository.save(chat);

        List<Long> remainingMemberIds = extractMemberIds(chat);
        socketEventPublisher.sendToUsers(
                remainingMemberIds,
                SocketEvents.QUEUE_SYSTEM_ALERT,
                new AlertPayload(chat.getId(), departingUser.getName() + " has left the group")
        );

        List<Long> notifyRefetchIds = new ArrayList<>(remainingMemberIds);
        notifyRefetchIds.add(currentUserId);
        socketEventPublisher.sendToUsers(notifyRefetchIds, SocketEvents.QUEUE_REFETCH, Map.of());

        return ApiResponse.ok("Left group successfully");
    }

    @Transactional(readOnly = true)
    public ChatDetailsResponse getChatDetails(Long currentUserId, Long chatId, boolean populate) {
        Chat chat = findChatWithMembersOrThrow(chatId);
        verifyMembership(chat, currentUserId);

        Long creatorId = chat.getCreator() != null ? chat.getCreator().getId() : null;
        List<?> members = populate
                ? chat.getMembers().stream()
                .map(m -> new UserSummaryDto(
                        m.getId(),
                        m.getName(),
                        m.getAvatar() != null ? m.getAvatar().getUrl() : null
                ))
                .toList()
                : extractMemberIds(chat);

        return new ChatDetailsResponse(
                true,
                new ChatDetailsDto(chat.getId(), chat.getName(), chat.isGroupChat(), creatorId, members)
        );
    }

    @Transactional
    public ApiResponse renameGroup(Long currentUserId, Long chatId, RenameGroupRequest request) {
        Chat chat = findChatWithMembersOrThrow(chatId);
        verifyGroupCreator(chat, currentUserId, "You are not allowed to rename this group");

        chat.setName(request.getName().trim());
        chatRepository.save(chat);

        socketEventPublisher.sendToUsers(extractMemberIds(chat), SocketEvents.QUEUE_REFETCH, Map.of());
        return ApiResponse.ok("Group renamed successfully");
    }

    @Transactional
    public ApiResponse deleteChat(Long currentUserId, Long chatId) {
        Chat chat = findChatWithMembersOrThrow(chatId);
        verifyMembership(chat, currentUserId);

        if (chat.isGroupChat()) {
            verifyGroupCreator(chat, currentUserId, "You are not allowed to delete this group");
        }

        List<Long> memberIds = extractMemberIds(chat);
        List<String> publicIds = messageAttachmentRepository.findPublicIdsByChatId(chatId);

        chatRepository.delete(chat);
        chatRepository.flush();
        cloudinaryService.deleteFiles(publicIds);

        socketEventPublisher.sendToUsers(memberIds, SocketEvents.QUEUE_REFETCH, Map.of());
        return ApiResponse.ok("Chat deleted successfully");
    }

    @Transactional(readOnly = true)
    public List<Long> getAuthorizedMemberIds(Long chatId, Long userId) {
        Chat chat = findChatWithMembersOrThrow(chatId);
        verifyMembership(chat, userId);
        return extractMemberIds(chat);
    }

    @Transactional(readOnly = true)
    public List<Long> getAuthorizedOtherMemberIds(Long chatId, Long userId) {
        Chat chat = findChatWithMembersOrThrow(chatId);
        verifyMembership(chat, userId);
        return chat.getMembers().stream()
                .map(User::getId)
                .filter(id -> !id.equals(userId))
                .toList();
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Chat findChatWithMembersOrThrow(Long chatId) {
        return chatRepository.findWithMembersById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat not found"));
    }

    private void verifyMembership(Chat chat, Long userId) {
        boolean isMember = chat.getMembers().stream().anyMatch(m -> m.getId().equals(userId));
        if (!isMember) {
            throw new ForbiddenException("You are not allowed to access this chat");
        }
    }

    private void verifyGroupCreator(Chat chat, Long userId, String forbiddenMessage) {
        if (!chat.isGroupChat()) {
            throw new BadRequestException("This operation is only allowed on group chats");
        }
        if (chat.getCreator() == null || !chat.getCreator().getId().equals(userId)) {
            throw new ForbiddenException(forbiddenMessage);
        }
    }

    private void verifyAllAreFriends(Long userId, Set<Long> targetUserIds) {
        Set<Long> friendIds = chatRepository.findFriendsByUserId(userId).stream()
                .map(User::getId)
                .collect(Collectors.toSet());
        boolean hasNonFriend = targetUserIds.stream().anyMatch(id -> !friendIds.contains(id));
        if (hasNonFriend) {
            throw new BadRequestException("You can only add your friends to a group");
        }
    }

    private List<Long> extractMemberIds(Chat chat) {
        return chat.getMembers().stream().map(User::getId).toList();
    }

    private ChatSummaryDto toChatSummaryDto(Chat chat, Long viewerId) {
        List<Long> otherMemberIds = chat.getMembers().stream()
                .map(User::getId)
                .filter(id -> !id.equals(viewerId))
                .toList();

        if (!chat.isGroupChat()) {
            User otherMember = chat.getMembers().stream()
                    .filter(m -> !m.getId().equals(viewerId))
                    .findFirst()
                    .orElse(null);

            String displayName = otherMember != null ? otherMember.getName() : chat.getName();
            List<String> avatar = (otherMember != null && otherMember.getAvatar() != null)
                    ? List.of(otherMember.getAvatar().getUrl())
                    : List.of();

            return new ChatSummaryDto(chat.getId(), false, displayName, avatar, otherMemberIds);
        }

        List<String> groupAvatars = chat.getMembers().stream()
                .limit(3)
                .map(m -> m.getAvatar() != null ? m.getAvatar().getUrl() : null)
                .filter(url -> url != null && !url.isBlank())
                .toList();

        return new ChatSummaryDto(chat.getId(), true, chat.getName(), groupAvatars, otherMemberIds);
    }
}
