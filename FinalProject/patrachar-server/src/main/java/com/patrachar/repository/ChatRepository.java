package com.patrachar.repository;

import com.patrachar.entity.Chat;
import com.patrachar.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatRepository extends JpaRepository<Chat, Long> {

    @EntityGraph(attributePaths = {"members", "creator"})
    List<Chat> findByMembersIdOrderByUpdatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"members", "creator"})
    List<Chat> findByCreatorIdAndGroupChatTrue(Long creatorId);

    @EntityGraph(attributePaths = {"members", "creator"})
    Optional<Chat> findWithMembersById(Long id);

    @EntityGraph(attributePaths = {"members", "creator"})
    @Query("SELECT c FROM Chat c ORDER BY c.updatedAt DESC")
    List<Chat> findAllWithMembersAndCreator();

    boolean existsByIdAndMembersId(Long chatId, Long userId);

    long countByGroupChatTrue();

    @Query("SELECT COUNT(c) FROM Chat c JOIN c.members m WHERE m.id = :userId AND c.groupChat = true")
    long countGroupsByMemberId(@Param("userId") Long userId);

    @Query("SELECT COUNT(c) FROM Chat c JOIN c.members m WHERE m.id = :userId AND c.groupChat = false")
    long countDirectChatsByMemberId(@Param("userId") Long userId);

    @Query("""
            SELECT COUNT(c) > 0 FROM Chat c
            JOIN c.members m1
            JOIN c.members m2
            WHERE c.groupChat = false
              AND m1.id = :userA
              AND m2.id = :userB
            """)
    boolean existsDirectChatBetween(@Param("userA") Long userA, @Param("userB") Long userB);

    @Query("SELECT m.id, c.groupChat, COUNT(c) FROM Chat c JOIN c.members m GROUP BY m.id, c.groupChat")
    List<Object[]> countChatsPerMemberAndType();

    @Query("""
            SELECT DISTINCT other FROM Chat c
            JOIN c.members me
            JOIN c.members other
            WHERE c.groupChat = false
              AND me.id = :userId
              AND other.id <> :userId
            """)
    List<User> findFriendsByUserId(@Param("userId") Long userId);
}
