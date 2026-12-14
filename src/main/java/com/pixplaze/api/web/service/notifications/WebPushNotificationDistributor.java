package com.pixplaze.api.web.service.notifications;

import com.pixplaze.api.web.mapper.WebPushSubscriptionMapper;
import com.pixplaze.api.web.repository.NotificationSubscriptionRepository;
import com.pixplaze.api.web.service.notifications.data.Notification;
import com.pixplaze.api.web.service.notifications.data.NotificationSenderType;
import com.pixplaze.api.web.service.notifications.data.NotificationType;
import com.the13haven.push2u.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebPushNotificationDistributor implements NotificationDistributor {

    private final PushSender pushSender;
    private final NotificationSubscriptionRepository repository;
    private final JsonMapper jsonMapper;
    private final WebPushSubscriptionMapper webPushSubscriptionMapper;

    @Override
    public NotificationSenderType type() {
        return NotificationSenderType.WEB_PUSH;
    }


    @Override
    public void send(List<Long> profileIds, Notification notification) {

    }

    @Override
    public void send(
            long profileId,
            Notification notification
    ) {
        var subscriptions = repository.findAllByUserId(profileId)
                .stream()
                .map(webPushSubscriptionMapper::toInfo)
                .toList();

        if (subscriptions.isEmpty()) {
            return;
        }

        byte[] payload;

        try {
            payload = jsonMapper.writeValueAsBytes(notification.payload());
        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Failed to serialize notification",
                    e
            );
        }

        var message = PushMessage.builder(payload)
                .ttl(Duration.ofHours(12))
                .urgency(
                        notification.type() == NotificationType.ONLINE
                                ? Urgency.LOW
                                : Urgency.NORMAL
                )
                .build();

        for (var stored : subscriptions) {
            var subscription = Subscription.fromBase64(
                    stored.endpoint(),
                    stored.p256dh(),
                    stored.auth()
            );

            var outcome = pushSender.send(subscription, message);

            switch (outcome) {
                case PushOutcome.Accepted accepted ->
                        log.debug(
                                "Web Push accepted: user={}, device={}, status={}",
                                profileId,
                                stored.deviceId(),
                                accepted.statusCode()
                        );

                case PushOutcome.SubscriptionExpired expired -> {
                    log.info(
                            "Removing expired push subscription: user={}, device={}",
                            profileId,
                            stored.deviceId()
                    );

                    repository.deleteByEndpoint(stored.endpoint());
                }

                case PushOutcome.RetryableFailure failure ->
                        log.warn(
                                "Temporary Web Push failure: user={}, status={}, retryAfter={}",
                                profileId,
                                failure.statusCode(),
                                failure.retryAfter()
                        );

                case PushOutcome.NonRetryableFailure failure ->
                        log.error(
                                "Permanent Web Push failure: user={}, status={}",
                                profileId,
                                failure.statusCode()
                        );

                case PushOutcome.SignerUnavailable unavailable -> {
                    log.error(
                            "VAPID signer unavailable; stopping fan-out"
                    );
                    return;
                }

                case PushOutcome.NotAttempted notAttempted ->
                        log.warn(
                                "Web Push was not attempted: user={}, reason={}",
                                profileId,
                                notAttempted.getClass().getSimpleName()
                        );

                case PushOutcome.Indeterminate indeterminate ->
                        log.warn(
                                "Web Push delivery is indeterminate: user={}, device={}",
                                profileId,
                                stored.deviceId()
                        );
            }
        }
    }
}