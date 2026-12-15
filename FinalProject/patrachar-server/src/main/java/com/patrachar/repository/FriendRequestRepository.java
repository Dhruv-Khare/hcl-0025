package com.patrachar.repository;

import com.patrachar.entity.FriendRequest;
import com.patrachar.entity.RequestStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {

    @Query("""
            SELECT fr FROM FriendRequest fr
            WHERE (fr.sender.id = :userA AND fr.receiver.id = :userB)
               OR (fr.sender.id = :userB AND fr.receiver.id = :userA)
            """)
    Optional<FriendRequest> findBetweenUsers(@Param("userA") Long userA,
                                             @Param("userB") Long userB);

    @EntityGraph(attributePaths = {"sender"})
    List<FriendRequest> findByReceiverIdAndStatusOrderByCreatedAtDesc(Long receiverId,
                                                                      RequestStatus status);
}
