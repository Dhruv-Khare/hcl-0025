package com.patrachar.repository;

import com.patrachar.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserName(String userName);

    boolean existsByUserName(String userName);

    @Query("""
            SELECT u FROM User u
            WHERE u.id <> :currentUserId
              AND LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%'))
              AND NOT EXISTS (
                  SELECT c FROM Chat c
                  JOIN c.members m1
                  JOIN c.members m2
                  WHERE c.groupChat = false
                    AND m1.id = :currentUserId
                    AND m2.id = u.id
              )
            """)
    List<User> searchNonFriends(@Param("currentUserId") Long currentUserId,
                                @Param("name") String name);
}
