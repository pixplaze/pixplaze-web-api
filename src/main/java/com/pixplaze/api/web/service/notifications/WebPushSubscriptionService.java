package com.pixplaze.api.web.service.notifications;

import com.pixplaze.api.web.mapper.WebPushSubscriptionMapper;
import com.pixplaze.api.web.repository.NotificationSubscriptionRepository;
import com.pixplaze.api.web.service.notifications.data.WebPushSubscriptionInfo;
import com.pixplaze.api.web.service.notifications.data.WebPushSubscriptionSynchronizationRequest;
import com.the13haven.push2u.EndpointAssessment;
import com.the13haven.push2u.EndpointPolicy;
import com.the13haven.push2u.Subscription;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WebPushSubscriptionService {

    private final NotificationSubscriptionRepository repository;
    private final EndpointPolicy endpointPolicy;
    private final WebPushSubscriptionMapper webPushSubscriptionMapper;

    private void validateSubscription(WebPushSubscriptionInfo subscription) {
        try {
            Subscription.fromBase64(
                    subscription.endpoint(),
                    subscription.p256dh(),
                    subscription.auth()
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid push subscription"
            );
        }
    }

    private void validateAssessment(WebPushSubscriptionInfo subscription) {
        var assessment = endpointPolicy.assess(
                URI.create(subscription.endpoint())
        );

        if (assessment instanceof EndpointAssessment.Refused) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Push endpoint is not allowed"
            );
        }
    }

    @Transactional
    public WebPushSubscriptionInfo synchronize(
            Long profileId,
            WebPushSubscriptionSynchronizationRequest request
    ) {
        final var subscription = webPushSubscriptionMapper.toInfo(profileId, request);
        validateSubscription(subscription);
        validateAssessment(subscription);
        return webPushSubscriptionMapper.toInfo(repository.upsert(subscription));
    }

    @Transactional
    public void unsubscribe(long userId, UUID deviceId) {
        repository.deleteByUserIdAndDeviceId(userId, deviceId);
    }
}
