package com.pixplaze.api.web.repository;

import com.pixplaze.api.web.service.notifications.data.WebPushSubscription;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationSubscriptionRepository {
    Optional<WebPushSubscription> findByEndpoint(String endpoint);

    List<WebPushSubscription> findAll();

    List<Long> findAllSubscribersId();

    List<WebPushSubscription> findAllByUserId(long userId);

    WebPushSubscription upsert(WebPushSubscription subscription);

    void deleteById(UUID id);

    void deleteByUserIdAndDeviceId(long userId, UUID deviceId);
}
