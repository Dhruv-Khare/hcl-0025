package com.patrachar.service;

import com.patrachar.config.AppProperties;
import com.patrachar.constant.AppConstants;
import com.patrachar.dto.request.AdminVerifyRequest;
import com.patrachar.dto.response.AdminChatDto;
import com.patrachar.dto.response.AdminChatsResponse;
import com.patrachar.dto.response.AdminMessageDto;
import com.patrachar.dto.response.AdminMessagesResponse;
import com.patrachar.dto.response.AdminStatsDto;
import com.patrachar.dto.response.AdminStatsResponse;
import com.patrachar.dto.response.AdminUserDto;
import com.patrachar.dto.response.AdminUsersResponse;
import com.patrachar.dto.response.ApiResponse;
import com.patrachar.dto.response.AttachmentDto;
import com.patrachar.dto.response.UserSummaryDto;
import com.patrachar.entity.Chat;
import com.patrachar.entity.Message;
import com.patrachar.entity.User;
import com.patrachar.exception.UnauthorizedException;
import com.patrachar.repository.ChatRepository;
import com.patrachar.repository.MessageRepository;
import com.patrachar.repository.UserRepository;
import com.patrachar.security.CookieUtil;
import com.patrachar.security.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private static final int ANALYTICS_DAYS = 7;

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final JwtService jwtService;
    private final CookieUtil cookieUtil;

    public ApiResponse verifyAdmin(AdminVerifyRequest request, HttpServletResponse response) {
        byte[] submitted = request.getSecretKey().getBytes(StandardCharsets.UTF_8);
        byte[] expected = appProperties.getAdmin().getSecretKey().getBytes(StandardCharsets.UTF_8);

        if (!MessageDigest.isEqual(submitted, expected)) {
            throw new UnauthorizedException("Invalid admin secret key");
        }

        String adminToken = jwtService.generateAdminToken();
        cookieUtil.addAdminCookie(response, adminToken);

        return ApiResponse.ok("Authenticated Successfully");
    }

    public ApiResponse logout(HttpServletResponse response) {
        cookieUtil.clearCookie(response, AppConstants.ADMIN_COOKIE_NAME);
        return ApiResponse.ok("Admin logged out successfully");
    }

    @Transactional(readOnly = true)
    public AdminUsersResponse getAllUsers() {
        Map<Long, Long> groupCounts = new HashMap<>();
        Map<Long, Long> friendCounts = new HashMap<>();

        for (Object[] row : chatRepository.countChatsPerMemberAndType()) {
            Long userId = ((Number) row[0]).longValue();
            boolean isGroup = Boolean.TRUE.equals(row[1]);
            long count = ((Number) row[2]).longValue();
            if (isGroup) {
                groupCounts.put(userId, count);
            } else {
                friendCounts.put(userId, count);
            }
        }

        List<AdminUserDto> users = userRepository.findAll().stream()
                .map(user -> new AdminUserDto(
                        user.getId(),
                        user.getName(),
                        user.getUserName(),
                        user.getAvatar() != null ? user.getAvatar().getUrl() : null,
                        groupCounts.getOrDefault(user.getId(), 0L),
                        friendCounts.getOrDefault(user.getId(), 0L)
                ))
                .toList();

        return new AdminUsersResponse(true, users);
    }

    @Transactional(readOnly = true)
    public AdminChatsResponse getAllChats() {
        Map<Long, Long> messageCounts = new HashMap<>();
        for (Object[] row : messageRepository.countMessagesGroupedByChat()) {
            Long chatId = ((Number) row[0]).longValue();
            long count = ((Number) row[1]).longValue();
            messageCounts.put(chatId, count);
        }

        List<AdminChatDto> chats = chatRepository.findAllWithMembersAndCreator().stream()
                .map(chat -> toAdminChatDto(chat, messageCounts.getOrDefault(chat.getId(), 0L)))
                .toList();

        return new AdminChatsResponse(true, chats);
    }

    @Transactional(readOnly = true)
    public AdminMessagesResponse getAllMessages() {
        List<AdminMessageDto> messages = messageRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toAdminMessageDto)
                .toList();
        return new AdminMessagesResponse(true, messages);
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalChats = chatRepository.count();
        long totalGroups = chatRepository.countByGroupChatTrue();
        long totalMessages = messageRepository.count();

        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate startDay = today.minusDays(ANALYTICS_DAYS - 1L);
        Instant startInstant = startDay.atStartOfDay(ZoneOffset.UTC).toInstant();

        long[] dailyCounts = new long[ANALYTICS_DAYS];
        for (Object[] row : messageRepository.countMessagesPerDaySince(startInstant)) {
            LocalDate msgDate = toLocalDate(row[0]);
            if (msgDate == null) {
                continue;
            }
            long offset = ChronoUnit.DAYS.between(startDay, msgDate);
            if (offset >= 0 && offset < ANALYTICS_DAYS) {
                dailyCounts[(int) offset] = ((Number) row[1]).longValue();
            }
        }

        List<Long> last7Days = new ArrayList<>(ANALYTICS_DAYS);
        for (long count : dailyCounts) {
            last7Days.add(count);
        }

        return new AdminStatsResponse(
                true,
                new AdminStatsDto(totalUsers, totalChats, totalGroups, totalMessages, last7Days)
        );
    }

    private AdminChatDto toAdminChatDto(Chat chat, long totalMessages) {
        List<String> avatars = chat.getMembers().stream()
                .limit(3)
                .map(m -> m.getAvatar() != null ? m.getAvatar().getUrl() : null)
                .filter(url -> url != null && !url.isBlank())
                .toList();

        List<UserSummaryDto> members = chat.getMembers().stream()
                .map(this::toUserSummary)
                .toList();

        UserSummaryDto creator = chat.getCreator() != null ? toUserSummary(chat.getCreator()) : null;

        return new AdminChatDto(
                chat.getId(),
                chat.getName(),
                chat.isGroupChat(),
                avatars,
                members,
                creator,
                members.size(),
                totalMessages
        );
    }

    private AdminMessageDto toAdminMessageDto(Message message) {
        List<AttachmentDto> attachments = message.getAttachments() == null
                ? List.of()
                : message.getAttachments().stream()
                .map(att -> new AttachmentDto(att.getPublicId(), att.getUrl()))
                .toList();

        return new AdminMessageDto(
                message.getId(),
                message.getContent(),
                attachments,
                toUserSummary(message.getSender()),
                message.getChat().getId(),
                message.getChat().isGroupChat(),
                message.getCreatedAt()
        );
    }

    private UserSummaryDto toUserSummary(User user) {
        String avatarUrl = user.getAvatar() != null ? user.getAvatar().getUrl() : null;
        return new UserSummaryDto(user.getId(), user.getName(), avatarUrl);
    }

    private LocalDate toLocalDate(Object rawDate) {
        if (rawDate == null) {
            return null;
        }
        if (rawDate instanceof LocalDate localDate) {
            return localDate;
        }
        if (rawDate instanceof Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return LocalDate.parse(rawDate.toString());
    }
}
