package com.patrachar.repository;

import com.patrachar.entity.MessageAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageAttachmentRepository extends JpaRepository<MessageAttachment, Long> {

    @Query("SELECT ma.publicId FROM MessageAttachment ma WHERE ma.message.chat.id = :chatId")
    List<String> findPublicIdsByChatId(@Param("chatId") Long chatId);
}
