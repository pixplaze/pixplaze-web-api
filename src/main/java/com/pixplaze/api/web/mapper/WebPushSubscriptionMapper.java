package com.pixplaze.api.web.mapper;

import com.pixplaze.api.web.data.db.tables.pojos.WebPushSubscription;
import com.pixplaze.api.web.service.notifications.data.WebPushSubscriptionInfo;
import com.pixplaze.api.web.service.notifications.data.WebPushSubscriptionSynchronizationRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WebPushSubscriptionMapper {
    @Mapping(target = "profileId", source = "profileId")
    @Mapping(target = "deviceId", source = "synchronizationRequest.deviceId")
    @Mapping(target = "endpoint", source = "synchronizationRequest.endpoint")
    @Mapping(target = "p256dh", source = "synchronizationRequest.keys.p256dh")
    @Mapping(target = "auth", source = "synchronizationRequest.keys.auth")
    WebPushSubscriptionInfo toInfo(Long profileId, WebPushSubscriptionSynchronizationRequest synchronizationRequest);

    WebPushSubscriptionInfo toInfo(WebPushSubscription webPushSubscription);
}
