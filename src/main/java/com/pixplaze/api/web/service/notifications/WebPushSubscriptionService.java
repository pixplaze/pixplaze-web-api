package com.pixplaze.api.web.service.notifications;

import com.pixplaze.api.web.repository.NotificationSubscriptionRepository;
import com.pixplaze.api.web.service.notifications.data.BrowserSubscription;
import com.pixplaze.api.web.service.notifications.data.WebPushSubscription;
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

    @Transactional
    public void sync(
            long userId,
            UUID deviceId,
            BrowserSubscription subscription
    ) {
        // null означает, что браузер больше не подписан.
        if (subscription == null) {
            repository.deleteByUserIdAndDeviceId(userId, deviceId);
            return;
        }

        final Subscription validated;

        try {
            validated = Subscription.fromBase64(
                    subscription.endpoint(),
                    subscription.keys().p256dh(),
                    subscription.keys().auth()
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid push subscription"
            );
        }

        // Проверяем endpoint по тому же allowlist,
        // который использует PushSender.
        var assessment = endpointPolicy.assess(
                URI.create(validated.endpoint())
        );

        if (assessment instanceof EndpointAssessment.Refused) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Push endpoint is not allowed"
            );
        }

        // Не допускаем привязку уже зарегистрированного
        // устройства к другому пользователю.
        repository.findByEndpoint(validated.endpoint())
                .filter(existing ->
                        existing.profileId() != userId || !existing.deviceId().equals(deviceId)
                )
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Subscription already belongs to another device"
                    );
                });

        repository.upsert(new WebPushSubscription(
                UUID.randomUUID(),
                userId,
                deviceId,
                validated.endpoint(),
                subscription.keys().p256dh(),
                subscription.keys().auth()
        ));
    }

    @Transactional
    public void unsubscribe(long userId, UUID deviceId) {
        repository.deleteByUserIdAndDeviceId(userId, deviceId);
    }
}
