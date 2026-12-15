package com.patrachar.repository;

import com.patrachar.entity.PinnedMessage;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PinnedMessageRepository extends JpaRepository<PinnedMessage, Long> {

    @EntityGraph(attributePaths = {"message", "message.sender", "pinnedBy"})
    List<PinnedMessage> findByChatIdOrderByPinnedAtDesc(Long chatId);

    boolean existsByChatIdAndMessageId(Long chatId, Long messageId);

    long countByChatId(Long chatId);

    Optional<PinnedMessage> findByChatIdAndMessageId(Long chatId, Long messageId);
}
