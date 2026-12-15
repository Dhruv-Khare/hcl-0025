package com.patrachar.service;

import com.patrachar.constant.AppConstants;
import com.patrachar.constant.SocketEvents;
import com.patrachar.dto.request.AcceptFriendRequestDto;
import com.patrachar.dto.request.LoginRequest;
import com.patrachar.dto.request.RegisterRequest;
import com.patrachar.dto.response.AcceptRequestResponse;
import com.patrachar.dto.response.ApiResponse;
import com.patrachar.dto.response.AuthResponse;
import com.patrachar.dto.response.AvatarDto;
import com.patrachar.dto.response.FriendNotificationDto;
import com.patrachar.dto.response.FriendsResponse;
import com.patrachar.dto.response.NotificationsResponse;
import com.patrachar.dto.response.UserDto;
import com.patrachar.dto.response.UserSearchResponse;
import com.patrachar.dto.response.UserSummaryDto;
import com.patrachar.entity.Avatar;
import com.patrachar.entity.Chat;
import com.patrachar.entity.FriendRequest;
import com.patrachar.entity.RequestStatus;
import com.patrachar.entity.User;
import com.patrachar.exception.BadRequestException;
import com.patrachar.exception.ForbiddenException;
import com.patrachar.exception.ResourceNotFoundException;
import com.patrachar.exception.UnauthorizedException;
import com.patrachar.repository.ChatRepository;
import com.patrachar.repository.FriendRequestRepository;
import com.patrachar.repository.UserRepository;
import com.patrachar.security.CookieUtil;
import com.patrachar.security.JwtService;
import com.patrachar.websocket.SocketEventPublisher;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ChatRepository chatRepository;
    private final FriendRequestRepository friendRequestRepository;
    private final CloudinaryService cloudinaryService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CookieUtil cookieUtil;
    private final SocketEventPublisher socketEventPublisher;

    @Transactional
    public AuthResponse register(RegisterRequest request, HttpServletResponse response) {
        MultipartFile avatarFile = request.getAvatar();
        validateAvatarImage(avatarFile);

        String trimmedUserName = request.getUserName().trim();
        if (userRepository.existsByUserName(trimmedUserName)) {
            throw new BadRequestException("Username already exists");
        }

        CloudinaryService.UploadResult uploaded = cloudinaryService.uploadFile(avatarFile);

        try {
            User user = User.builder()
                    .name(request.getName().trim())
                    .userName(trimmedUserName)
                    .bio(request.getBio().trim())
                    .passwordHash(passwordEncoder.encode(request.getPassword()))
                    .avatar(Avatar.builder()
                            .publicId(uploaded.publicId())
                            .url(uploaded.url())
                            .build())
                    .build();

            User savedUser = userRepository.save(user);
            String token = jwtService.generateUserToken(savedUser);
            cookieUtil.addUserCookie(response, token);

            return new AuthResponse(true, "User created successfully", toUserDto(savedUser));
        } catch (RuntimeException ex) {
            // Avoid orphaned Cloudinary assets if DB persistence fails
            cloudinaryService.deleteFiles(List.of(uploaded.publicId()));
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request, HttpServletResponse response) {
        User user = userRepository.findByUserName(request.getUserName().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        String token = jwtService.generateUserToken(user);
        cookieUtil.addUserCookie(response, token);

        return new AuthResponse(true, "Welcome back, " + user.getName(), toUserDto(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse getMe(Long userId) {
        User user = findUserOrThrow(userId);
        return new AuthResponse(true, null, toUserDto(user));
    }

    public ApiResponse logout(HttpServletResponse response) {
        cookieUtil.clearCookie(response, AppConstants.USER_COOKIE_NAME);
        return ApiResponse.ok("Logged out successfully");
    }

    @Transactional(readOnly = true)
    public UserSearchResponse searchUsers(Long currentUserId, String name) {
        String query = name == null ? "" : name.trim();
        List<UserSummaryDto> users = userRepository.searchNonFriends(currentUserId, query).stream()
                .map(this::toUserSummary)
                .toList();
        return new UserSearchResponse(true, users);
    }

    @Transactional
    public ApiResponse sendFriendRequest(Long senderId, Long receiverId) {
        if (senderId.equals(receiverId)) {
            throw new BadRequestException("Cannot send a friend request to yourself");
        }

        User sender = findUserOrThrow(senderId);
        User receiver = findUserOrThrow(receiverId);

        if (chatRepository.existsDirectChatBetween(senderId, receiverId)) {
            throw new BadRequestException("You are already friends");
        }

        if (friendRequestRepository.findBetweenUsers(senderId, receiverId).isPresent()) {
            throw new BadRequestException("Friend request already sent");
        }

        FriendRequest friendRequest = FriendRequest.builder()
                .sender(sender)
                .receiver(receiver)
                .status(RequestStatus.PENDING)
                .build();
        friendRequestRepository.save(friendRequest);

        socketEventPublisher.sendToUser(receiverId, SocketEvents.QUEUE_REQUESTS, Map.of());
        return ApiResponse.ok("Friend request sent");
    }

    @Transactional(readOnly = true)
    public NotificationsResponse getNotifications(Long currentUserId) {
        List<FriendNotificationDto> notifications = friendRequestRepository
                .findByReceiverIdAndStatusOrderByCreatedAtDesc(currentUserId, RequestStatus.PENDING)
                .stream()
                .map(fr -> new FriendNotificationDto(fr.getId(), toUserSummary(fr.getSender())))
                .toList();
        return new NotificationsResponse(true, notifications);
    }

    @Transactional
    public AcceptRequestResponse acceptFriendRequest(Long currentUserId, AcceptFriendRequestDto request) {
        FriendRequest friendRequest = friendRequestRepository.findById(request.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        if (!friendRequest.getReceiver().getId().equals(currentUserId)) {
            throw new ForbiddenException("You are not authorized to respond to this request");
        }

        if (!Boolean.TRUE.equals(request.getAccept())) {
            friendRequestRepository.delete(friendRequest);
            return new AcceptRequestResponse(true, "Friend request rejected", null);
        }

        User sender = friendRequest.getSender();
        User receiver = friendRequest.getReceiver();

        if (!chatRepository.existsDirectChatBetween(sender.getId(), receiver.getId())) {
            Chat directChat = Chat.builder()
                    .name(sender.getName() + "-" + receiver.getName())
                    .groupChat(false)
                    .members(new LinkedHashSet<>(List.of(sender, receiver)))
                    .build();
            chatRepository.save(directChat);
        }

        friendRequestRepository.delete(friendRequest);

        socketEventPublisher.sendToUsers(
                List.of(sender.getId(), receiver.getId()),
                SocketEvents.QUEUE_REFETCH,
                Map.of()
        );

        return new AcceptRequestResponse(true, "Friend request accepted", sender.getId());
    }

    @Transactional(readOnly = true)
    public FriendsResponse getFriends(Long currentUserId, Long chatId) {
        List<UserSummaryDto> friends = chatRepository.findFriendsByUserId(currentUserId).stream()
                .map(this::toUserSummary)
                .toList();

        if (chatId == null) {
            return new FriendsResponse(true, friends, null);
        }

        Chat chat = chatRepository.findWithMembersById(chatId)
                .orElseThrow(() -> new ResourceNotFoundException("Chat not found"));

        boolean isMember = chat.getMembers().stream()
                .anyMatch(member -> member.getId().equals(currentUserId));
        if (!isMember) {
            throw new ForbiddenException("You are not allowed to access this chat");
        }

        Set<Long> existingMemberIds = chat.getMembers().stream()
                .map(User::getId)
                .collect(Collectors.toSet());

        List<UserSummaryDto> availableFriends = friends.stream()
                .filter(friend -> !existingMemberIds.contains(friend.id()))
                .toList();

        return new FriendsResponse(true, null, availableFriends);
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private void validateAvatarImage(MultipartFile avatarFile) {
        if (avatarFile == null || avatarFile.isEmpty()) {
            throw new BadRequestException("Please upload a profile avatar");
        }
        if (avatarFile.getSize() > AppConstants.MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("File exceeds 5 MB limit");
        }
        String contentType = avatarFile.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BadRequestException("Avatar must be an image file");
        }
    }

    private UserDto toUserDto(User user) {
        Avatar avatar = user.getAvatar();
        AvatarDto avatarDto = avatar == null
                ? null
                : new AvatarDto(avatar.getPublicId(), avatar.getUrl());

        return new UserDto(
                user.getId(),
                user.getName(),
                user.getUserName(),
                user.getBio(),
                avatarDto,
                user.getCreatedAt()
        );
    }

    private UserSummaryDto toUserSummary(User user) {
        String avatarUrl = user.getAvatar() != null ? user.getAvatar().getUrl() : null;
        return new UserSummaryDto(user.getId(), user.getName(), avatarUrl);
    }
}
