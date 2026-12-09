package com.pixplaze.api.web.service.notifications.data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SyncSubscriptionRequest(
        @NotNull UUID deviceId,
        @Valid
        BrowserSubscription subscription
) {}
