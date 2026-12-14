package com.pixplaze.api.web.service.notifications.data;

import java.util.Map;

public record NotificationPayload(
        String title,
        String body,
        String url,
        Map<String, Object> data
) {}