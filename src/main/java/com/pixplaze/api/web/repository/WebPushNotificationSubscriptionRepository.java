package com.pixplaze.api.web.repository;

import com.pixplaze.api.web.service.notifications.data.WebPushSubscription;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.pixplaze.api.web.data.db.Tables.WEB_PUSH_SUBSCRIPTION;

@Repository
@RequiredArgsConstructor
public class WebPushNotificationSubscriptionRepository implements NotificationSubscriptionRepository {

        private final DSLContext dslContext;

        @Override
        public Optional<WebPushSubscription> findByEndpoint(String endpoint) {
            final var wps = WEB_PUSH_SUBSCRIPTION;
            return dslContext.select(
                            wps.ID,
                            wps.PROFILE_ID,
                            wps.DEVICE_ID,
                            wps.ENDPOINT,
                            wps.P256DH,
                            wps.AUTH
                    ).from(WEB_PUSH_SUBSCRIPTION)
                    .where(WEB_PUSH_SUBSCRIPTION.ENDPOINT.eq(endpoint))
                    .fetchOptional(Records.mapping(WebPushSubscription::new));
        }

    @Override
    public List<WebPushSubscription> findAll() {
        final var wps = WEB_PUSH_SUBSCRIPTION;
        return dslContext.select(
                        wps.ID,
                        wps.PROFILE_ID,
                        wps.DEVICE_ID,
                        wps.ENDPOINT,
                        wps.P256DH,
                        wps.AUTH
                ).from(WEB_PUSH_SUBSCRIPTION)
                .fetch(Records.mapping(WebPushSubscription::new));
    }

    @Override
    public List<Long> findAllSubscribersId() {
        return dslContext.select(WEB_PUSH_SUBSCRIPTION.PROFILE_ID)
                .from(WEB_PUSH_SUBSCRIPTION)
                .fetch(WEB_PUSH_SUBSCRIPTION.PROFILE_ID);
    }

    @Override
    public List<WebPushSubscription> findAllByUserId(long userId) {
        final var wps = WEB_PUSH_SUBSCRIPTION;
        return dslContext.select(
                        wps.ID,
                        wps.PROFILE_ID,
                        wps.DEVICE_ID,
                        wps.ENDPOINT,
                        wps.P256DH,
                        wps.AUTH
                )
                .from(WEB_PUSH_SUBSCRIPTION)
                .where(WEB_PUSH_SUBSCRIPTION.PROFILE_ID.eq(userId))
                .fetch(Records.mapping(WebPushSubscription::new));
        }

        @Override
        public WebPushSubscription upsert(WebPushSubscription subscription) {
            final var wps = WEB_PUSH_SUBSCRIPTION;
            final var now = OffsetDateTime.now(ZoneOffset.UTC);

            dslContext.insertInto(wps)
                    .set(wps.ID, subscription.id())
                    .set(wps.PROFILE_ID, subscription.profileId())
                    .set(wps.DEVICE_ID, subscription.deviceId())
                    .set(wps.ENDPOINT, subscription.endpoint())
                    .set(wps.P256DH, subscription.p256dh())
                    .set(wps.AUTH, subscription.auth())
                    .onConflict(wps.PROFILE_ID, wps.DEVICE_ID)
                    .doUpdate()
                    .set(wps.ENDPOINT, subscription.endpoint())
                    .set(wps.P256DH, subscription.p256dh())
                    .set(wps.AUTH, subscription.auth())
                    .set(wps.UPDATED_AT, now)
                    .execute();

            return null; // TODO
        }

        @Override
        public void deleteById(UUID id) {
            dslContext.deleteFrom(WEB_PUSH_SUBSCRIPTION)
                    .where(WEB_PUSH_SUBSCRIPTION.ID.eq(id))
                    .execute();
        }

        @Override
        public void deleteByUserIdAndDeviceId(long userId, UUID deviceId) {
            dslContext.deleteFrom(WEB_PUSH_SUBSCRIPTION)
                    .where(WEB_PUSH_SUBSCRIPTION.PROFILE_ID.eq(userId))
                    .and(WEB_PUSH_SUBSCRIPTION.DEVICE_ID.eq(deviceId))
                    .execute();
        }
    }