package com.patrachar.constant;

public final class SocketEvents {

    // Private constructor to prevent object creation
    private SocketEvents() {
        throw new UnsupportedOperationException(
                "SocketEvents class cannot be instantiated"
        );
    }

    // ==================== Socket Event Names ====================

    public static final String NEW_MESSAGE = "NEW_MESSAGE";
    public static final String NEW_MESSAGE_ALERT = "NEW_MESSAGE_ALERT";

    public static final String START_TYPING = "START_TYPING";
    public static final String STOP_TYPING = "STOP_TYPING";

    public static final String CHAT_JOINED = "CHAT_JOINED";
    public static final String CHAT_LEAVED = "CHAT_LEAVED";

    public static final String ONLINEUSER = "ONLINEUSER";

    public static final String NEW_REQUEST = "NEW_REQUEST";
    public static final String REFETCH_CHATS = "REFETCH_CHATS";

    public static final String ALERT = "ALERT";

    public static final String MESSAGE_PINNED = "MESSAGE_PINNED";
    public static final String MESSAGE_UNPINNED = "MESSAGE_UNPINNED";


    // ==================== STOMP Destination Paths ====================

    public static final String QUEUE_MESSAGES = "/queue/messages";
    public static final String QUEUE_ALERTS = "/queue/alerts";
    public static final String QUEUE_TYPING = "/queue/typing";
    public static final String QUEUE_ONLINE = "/queue/online";
    public static final String QUEUE_REQUESTS = "/queue/requests";
    public static final String QUEUE_REFETCH = "/queue/refetch";
    public static final String QUEUE_SYSTEM_ALERT = "/queue/system-alert";
    public static final String QUEUE_PINS = "/queue/pins";

    // ==================== STOMP Topic Paths ====================

    public static final String TOPIC_ONLINE_USERS = "/topic/online-users";

}