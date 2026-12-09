package com.pixplaze.api.web.service.server;

import com.pixplaze.api.ext.data.server.MinecraftServerInfo;
import com.pixplaze.api.ext.data.sync.event.*;
import com.pixplaze.api.web.repository.MinecraftPlayerRepository;
import com.pixplaze.api.web.service.FriendService;
import com.pixplaze.api.web.service.MinecraftServerService;
import com.pixplaze.api.web.service.ProfilePlayerService;
import com.pixplaze.api.web.service.notifications.NotificationService;
import com.pixplaze.api.web.service.notifications.data.Notification;
import com.pixplaze.api.web.service.notifications.data.NotificationPayload;
import com.pixplaze.api.web.service.notifications.data.NotificationType;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
public class MinecraftServerSynchronizationService {
    private final ApplicationEventPublisher eventPublisher;
    private final NotificationService notificationService;
    private final MinecraftServerService minecraftServerService;
    private final ProfilePlayerService profilePlayerService;
    private final FriendService friendService;
    private final MinecraftPlayerRepository minecraftPlayerRepository;

    public MinecraftServerSynchronizationService(ApplicationEventPublisher eventPublisher, NotificationService notificationService, MinecraftServerService minecraftServerService, ProfilePlayerService profilePlayerService, FriendService friendService, MinecraftPlayerRepository minecraftPlayerRepository) {
        this.eventPublisher = eventPublisher;
        this.notificationService = notificationService;
        this.minecraftServerService = minecraftServerService;
        this.profilePlayerService = profilePlayerService;
        this.friendService = friendService;
        this.minecraftPlayerRepository = minecraftPlayerRepository;
    }

    public void synchronize(Set<SynchronizationEvent> synchronizationEventBatch) {
        synchronizationEventBatch.forEach(eventPublisher::publishEvent);
    }

    @EventListener
    public void onPlayerCommand(PlayerCommandSyncEvent event) {}

    @EventListener
    public void onPlayerJoin(PlayerJoinSyncEvent event) {
        log.info("Player {} is online on server.", event.playerName());


        final var minecraftServer = minecraftServerService.getServerInfo(event.serverId());
        final var profile = profilePlayerService.findProfile(event.playerUuid());

        if (profile.isEmpty()) {
            return;
        }

        final var eventProfile = profile.get();
        final var interestedProfileIds = findInterestedProfiles(eventProfile.getId());
        final var onlineNotification = createPlayerJoinNotification(event, minecraftServer);
        interestedProfileIds.forEach(p -> notificationService.notifyUser(p, onlineNotification));
    }

    private static @NonNull Notification createPlayerJoinNotification(PlayerJoinSyncEvent event, MinecraftServerInfo minecraftServer) {
        final var currentOnlineString = "(" + event.list().online() + "/" + event.list().max() + ")";
        return new Notification(
                NotificationType.ONLINE,
                new NotificationPayload(
                        minecraftServer.name(),
                        event.playerName() + " играет на сервере " + minecraftServer.name() + " " +
                        currentOnlineString,
                        "/servers/" + minecraftServer.id(),
                        new HashMap<>() {{
                            put("serverId", minecraftServer.id());
                            put("online", event.list());
                        }}
        ));
    }

    private List<Long> findInterestedProfiles(Long profileId) {
        final var interestedProfileIds = friendService.findMutualFriendIds(profileId);
        interestedProfileIds.add(1L);
        return interestedProfileIds;
    }

    @EventListener
    public void onMinecraftServerStartup(ServerStartupSyncEvent event) {
        final var minecraftServer = minecraftServerService.getServerInfo(event.serverId());
        final var notification = createServerStartupNotification(minecraftServer);
        final var interestedProfileIds = minecraftPlayerRepository.findAllPlayerProfiles(event.serverId());

        interestedProfileIds.forEach(id -> notificationService.notifyUser(id, notification));
    }

    private static @NonNull Notification createServerStartupNotification(MinecraftServerInfo minecraftServerInfo) {
        return new Notification(
                NotificationType.MESSAGE,
                new NotificationPayload(
                        minecraftServerInfo.name(),
                        "Сервер '" + minecraftServerInfo.name() + "' снова онлайн!",
                        "/servers/" + minecraftServerInfo.id(),
                        Map.of()
                )
        );
    }

    @EventListener
    public void onMinecraftServerShutdown(ServerShutdownSyncEvent event) {
        final var minecraftServer = minecraftServerService.getServerInfo(event.serverId());
        final var notification = createServerShutdownNotification(minecraftServer);
        final var interestedProfileIds = minecraftPlayerRepository.findAllPlayerProfiles(event.serverId());

        interestedProfileIds.forEach(id -> notificationService.notifyUser(id, notification));
    }

    private static @NonNull Notification createServerShutdownNotification(MinecraftServerInfo minecraftServerInfo) {
        return new Notification(
                NotificationType.MESSAGE,
                new NotificationPayload(
                        minecraftServerInfo.name(),
                        "Сервер '" + minecraftServerInfo.name() + "' отключен!",
                        "/servers/" + minecraftServerInfo.id(),
                        Map.of()
                )
        );
    }

    @EventListener
    public void onMinecraftServerBroadcast(ServerBroadcastSyncEvent event) {
        final var minecraftServer = minecraftServerService.getServerInfo(event.serverId());
        final var notification = createServerBroadcastNotification(event, minecraftServer);
        final var interestedProfileIds = minecraftPlayerRepository.findAllPlayerProfiles(event.serverId());

        interestedProfileIds.forEach(id -> notificationService.notifyUser(id, notification));
    }

    private static Notification createServerBroadcastNotification(ServerBroadcastSyncEvent event, MinecraftServerInfo minecraftServerInfo) {
        return new Notification(
                NotificationType.MESSAGE,
                new NotificationPayload(
                        minecraftServerInfo.name(),
                        event.message(),
                        "/servers/" + minecraftServerInfo.id() + "/chat",
                        Map.of()
                )
        );
    }
}
