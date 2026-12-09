package com.pixplaze.api.web.service.notifications.data;

import java.util.UUID;

public record WebPushSubscription(
        UUID id,
        long profileId,
        UUID deviceId,
        String endpoint,
        String p256dh,
        String auth
) {}
