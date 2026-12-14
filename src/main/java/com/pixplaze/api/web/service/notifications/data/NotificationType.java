package com.pixplaze.api.web.service.notifications.data;

public enum NotificationType {
    MESSAGE(true), // MINECRAF_SERVER_SYNCHRONIZATION
    ONLINE(false); // ?

    private final boolean defaultEnabled;

    NotificationType(boolean defaultEnabled) {
        this.defaultEnabled = defaultEnabled;
    }

    public boolean defaultEnabled() {
        return defaultEnabled;
    }
}