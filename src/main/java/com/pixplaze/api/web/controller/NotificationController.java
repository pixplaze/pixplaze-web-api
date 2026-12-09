package com.pixplaze.api.web.controller;

import com.pixplaze.api.web.data.user.ApplicationClientPrincipal;
import com.pixplaze.api.web.service.notifications.NotificationService;
import com.pixplaze.api.web.service.notifications.WebPushSubscriptionService;
import com.pixplaze.api.web.service.notifications.data.Notification;
import com.pixplaze.api.web.service.notifications.data.SyncSubscriptionRequest;
import com.the13haven.push2u.VapidSigner;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final WebPushSubscriptionService subscriptions;
    private final VapidSigner vapidSigner;
    private final NotificationService notificationService;

    /**
     * Публичный VAPID-ключ для PushManager.subscribe().
     */
    @GetMapping("/key")
    public String vapidPublicKey() {
        return vapidSigner.publicKeyBase64Url();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/broadcast")
    public ResponseEntity<Void> broadcast(
            @RequestBody Notification notificationPayload
    ) {
        notificationService.broadcast(notificationPayload);
        return ResponseEntity.noContent().build();
    }

    /**
     * Синхронизация подписки текущего устройства.
     * subscription == null означает отсутствие подписки.
     */
    @PutMapping("/subscriptions")
    public ResponseEntity<Void> syncSubscription(
            @AuthenticationPrincipal ApplicationClientPrincipal clientPrincipal,
            @Valid @RequestBody SyncSubscriptionRequest request
    ) {
        subscriptions.sync(
                clientPrincipal.getId(),
                request.deviceId(),
                request.subscription()
        );

        return ResponseEntity.noContent().build();
    }

    /**
     * Отвязка конкретного устройства от аккаунта.
     */
    @DeleteMapping("/subscriptions/{deviceId}")
    public ResponseEntity<Void> unsubscribe(
            @AuthenticationPrincipal ApplicationClientPrincipal clientPrincipal,
            @PathVariable UUID deviceId
    ) {
        subscriptions.unsubscribe(
                clientPrincipal.getId(),
                deviceId
        );

        return ResponseEntity.noContent().build();
    }
}