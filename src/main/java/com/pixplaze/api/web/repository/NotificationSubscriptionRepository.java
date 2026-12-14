package com.pixplaze.api.web.repository;

import com.pixplaze.api.web.data.db.tables.pojos.WebPushSubscription;
import com.pixplaze.api.web.service.notifications.data.WebPushSubscriptionInfo;

import java.util.List;
import java.util.UUID;

public interface NotificationSubscriptionRepository {

    List<Long> findAllSubscribersId();

    List<WebPushSubscription> findAllByUserId(long profileId);

    WebPushSubscription upsert(WebPushSubscriptionInfo subscription);

    void deleteByEndpoint(String endpoint);

    void deleteByUserIdAndDeviceId(long userId, UUID deviceId);
}
