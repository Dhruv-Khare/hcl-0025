package com.patrachar.websocket;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OnlineUserRegistry {

    private final ConcurrentHashMap<Long, Set<String>> userSessions = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> sessionToUser = new ConcurrentHashMap<>();

    public boolean registerSession(Long userId, String sessionId) {
        if (userId == null || sessionId == null) {
            return false;
        }
        sessionToUser.put(sessionId, userId);
        Set<String> sessions = userSessions.computeIfAbsent(userId, ignored -> ConcurrentHashMap.newKeySet());
        boolean wasEmpty = sessions.isEmpty();
        sessions.add(sessionId);
        return wasEmpty;
    }

    public Optional<Long> removeSession(String sessionId) {
        if (sessionId == null) {
            return Optional.empty();
        }
        Long userId = sessionToUser.remove(sessionId);
        if (userId == null) {
            return Optional.empty();
        }

        final boolean[] wentOffline = {false};
        userSessions.computeIfPresent(userId, (ignored, sessions) -> {
            sessions.remove(sessionId);
            if (sessions.isEmpty()) {
                wentOffline[0] = true;
                return null;
            }
            return sessions;
        });

        return wentOffline[0] ? Optional.of(userId) : Optional.empty();
    }

    public List<String> getOnlineUserIds() {
        return userSessions.keySet().stream()
                .map(String::valueOf)
                .sorted()
                .toList();
    }
}
