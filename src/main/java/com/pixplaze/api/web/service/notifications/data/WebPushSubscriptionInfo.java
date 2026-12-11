package com.pixplaze.api.web.service.notifications.data;

import java.util.UUID;

public record WebPushSubscriptionInfo(
        Long profileId,
        UUID deviceId,
        String endpoint,
        String p256dh,
        String auth
) {}
