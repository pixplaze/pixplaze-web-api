package com.pixplaze.api.web.repository;

//import com.pixplaze.api.web.service.notifications.data.WebPushSubscription;
import com.pixplaze.api.web.data.db.tables.pojos.WebPushSubscription;
import com.pixplaze.api.web.service.notifications.data.WebPushSubscriptionInfo;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.Records;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static com.pixplaze.api.web.data.db.Tables.PROFILE;
import static com.pixplaze.api.web.data.db.Tables.WEB_PUSH_SUBSCRIPTION;

@Repository
@RequiredArgsConstructor
public class WebPushNotificationSubscriptionRepository implements NotificationSubscriptionRepository {

        private final DSLContext dslContext;

    @Override
    public List<Long> findAllSubscribersId() {
        return dslContext.select(WEB_PUSH_SUBSCRIPTION.PROFILE_ID)
                .from(WEB_PUSH_SUBSCRIPTION)
                .fetch(WEB_PUSH_SUBSCRIPTION.PROFILE_ID);
    }

    @Override
    public List<WebPushSubscription> findAllByUserId(long profileId) {
        final var wps = WEB_PUSH_SUBSCRIPTION;
        return dslContext.select(
                        wps.PROFILE_ID,
                        wps.DEVICE_ID,
                        wps.ENDPOINT,
                        wps.P256DH,
                        wps.AUTH
                )
                .from(WEB_PUSH_SUBSCRIPTION)
                .where(WEB_PUSH_SUBSCRIPTION.PROFILE_ID.eq(profileId))
                .fetchInto(WebPushSubscription.class);
        }

        @Override
        public WebPushSubscription upsert(WebPushSubscriptionInfo subscription) {
            final var wps = WEB_PUSH_SUBSCRIPTION;
            final var now = OffsetDateTime.now(ZoneOffset.UTC);

            // Блокируем профиль до завершения транзакции.
            var profileId = dslContext.select(PROFILE.ID)
                    .from(PROFILE)
                    .where(PROFILE.ID.eq(subscription.profileId()))
                    .forUpdate()
                    .fetchOne(PROFILE.ID);

            if (profileId == null) {
                throw new IllegalStateException("Profile not found");
            }

            // 1. Ищем по endpoint.
            var existing = dslContext.selectFrom(wps)
                    .where(wps.PROFILE_ID.eq(profileId))
                    .and(wps.ENDPOINT.eq(subscription.endpoint()))
                    .fetchOne();

            // 2. Ищем по deviceId.
            if (existing == null && subscription.deviceId() != null) {
                existing = dslContext.selectFrom(wps)
                        .where(wps.PROFILE_ID.eq(profileId))
                        .and(wps.DEVICE_ID.eq(subscription.deviceId()))
                        .fetchOne();
            }

            // 3. Обновляем существующую подписку.
            if (existing != null) {
                return dslContext.update(wps)
                        .set(wps.ENDPOINT, subscription.endpoint())
                        .set(wps.P256DH, subscription.p256dh())
                        .set(wps.AUTH, subscription.auth())
                        .set(wps.UPDATED_AT, now)
                        .where(wps.PROFILE_ID.eq(profileId))
                        .and(wps.ENDPOINT.eq(existing.get(wps.ENDPOINT)))
                        .returning(
                                wps.PROFILE_ID,
                                wps.DEVICE_ID,
                                wps.ENDPOINT,
                                wps.P256DH,
                                wps.AUTH
                        )
                        .fetchOneInto(WebPushSubscription.class);
            }

            // 4. Создаём новую подписку.
            return dslContext.insertInto(wps)
                    .set(wps.PROFILE_ID, profileId)
                    .set(wps.DEVICE_ID, subscription.deviceId() != null
                            ? subscription.deviceId()
                            : UUID.randomUUID())
                    .set(wps.ENDPOINT, subscription.endpoint())
                    .set(wps.P256DH, subscription.p256dh())
                    .set(wps.AUTH, subscription.auth())
                    .set(wps.CREATED_AT, now)
                    .set(wps.UPDATED_AT, now)
                    .returning()
                    .fetchOneInto(WebPushSubscription.class);
        }

        @Override
        public void deleteByEndpoint(String endpoint) {
            dslContext.deleteFrom(WEB_PUSH_SUBSCRIPTION)
                    .where(WEB_PUSH_SUBSCRIPTION.ENDPOINT.eq(endpoint))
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