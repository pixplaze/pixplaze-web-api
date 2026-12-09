package com.pixplaze.api.web.service.notifications.data;

public record Notification(
        NotificationType type,
        NotificationPayload payload
) {}