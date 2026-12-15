package com.patrachar.repository;

import com.patrachar.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @EntityGraph(attributePaths = {"sender", "attachments"})
    Page<Message> findByChatId(Long chatId, Pageable pageable);

    long countByChatIdAndCreatedAtGreaterThan(Long chatId, Instant createdAt);

    long countByChatId(Long chatId);

    @EntityGraph(attributePaths = {"sender", "chat", "attachments"})
    List<Message> findAllByOrderByCreatedAtDesc();

    @Query(
            value = """
                    SELECT * FROM messages
                    WHERE chat_id = :chatId
                      AND content IS NOT NULL
                      AND content <> ''
                      AND content NOT LIKE 'ENC:%'
                      AND MATCH(content) AGAINST(:booleanQuery IN BOOLEAN MODE)
                    ORDER BY created_at DESC
                    """,
            countQuery = """
                    SELECT COUNT(*) FROM messages
                    WHERE chat_id = :chatId
                      AND content IS NOT NULL
                      AND content <> ''
                      AND content NOT LIKE 'ENC:%'
                      AND MATCH(content) AGAINST(:booleanQuery IN BOOLEAN MODE)
                    """,
            nativeQuery = true
    )
    Page<Message> searchInChatFullText(@Param("chatId") Long chatId,
                                       @Param("booleanQuery") String booleanQuery,
                                       Pageable pageable);

    @EntityGraph(attributePaths = {"sender"})
    @Query("""
            SELECT m FROM Message m
            WHERE m.chat.id = :chatId
              AND m.content IS NOT NULL
              AND m.content <> ''
              AND m.content NOT LIKE 'ENC:%'
              AND LOWER(m.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
            ORDER BY m.createdAt DESC
            """)
    Page<Message> searchInChatLike(@Param("chatId") Long chatId,
                                   @Param("keyword") String keyword,
                                   Pageable pageable);

    @Query(
            value = """
                    SELECT m.* FROM messages m
                    INNER JOIN chat_members cm ON cm.chat_id = m.chat_id
                    WHERE cm.user_id = :userId
                      AND m.content IS NOT NULL
                      AND m.content <> ''
                      AND m.content NOT LIKE 'ENC:%'
                      AND MATCH(m.content) AGAINST(:booleanQuery IN BOOLEAN MODE)
                    ORDER BY m.created_at DESC
                    """,
            countQuery = """
                    SELECT COUNT(*) FROM messages m
                    INNER JOIN chat_members cm ON cm.chat_id = m.chat_id
                    WHERE cm.user_id = :userId
                      AND m.content IS NOT NULL
                      AND m.content <> ''
                      AND m.content NOT LIKE 'ENC:%'
                      AND MATCH(m.content) AGAINST(:booleanQuery IN BOOLEAN MODE)
                    """,
            nativeQuery = true
    )
    Page<Message> searchGlobalFullText(@Param("userId") Long userId,
                                       @Param("booleanQuery") String booleanQuery,
                                       Pageable pageable);

    @EntityGraph(attributePaths = {"sender", "chat"})
    @Query("""
            SELECT m FROM Message m
            WHERE m.chat.id IN (
                SELECT c.id FROM Chat c JOIN c.members cm WHERE cm.id = :userId
            )
              AND m.content IS NOT NULL
              AND m.content <> ''
              AND m.content NOT LIKE 'ENC:%'
              AND LOWER(m.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
            ORDER BY m.createdAt DESC
            """)
    Page<Message> searchGlobalLike(@Param("userId") Long userId,
                                   @Param("keyword") String keyword,
                                   Pageable pageable);

    @Query(
            value = """
                    SELECT DATE(created_at) AS msgDate, COUNT(*) AS total
                    FROM messages
                    WHERE created_at >= :startDate
                    GROUP BY DATE(created_at)
                    """,
            nativeQuery = true
    )
    List<Object[]> countMessagesPerDaySince(@Param("startDate") Instant startDate);

    @Query("SELECT m.chat.id, COUNT(m) FROM Message m GROUP BY m.chat.id")
    List<Object[]> countMessagesGroupedByChat();
}
