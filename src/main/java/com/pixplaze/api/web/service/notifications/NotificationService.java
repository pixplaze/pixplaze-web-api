package com.pixplaze.api.web.service.notifications;

import com.pixplaze.api.web.repository.NotificationSubscriptionRepository;
import com.pixplaze.api.web.service.notifications.data.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationSubscriptionRepository subscriptionRepository;
    private final List<NotificationDistributor> senders;

    /**
     * Вызывается из бизнес-логики приложения:
     * создание сообщения, изменение статуса онлайна и т.д.
     */
    public void notifyUser(
            long profileId,
            Notification notification
    ) {
        for (var channel : senders) {
            channel.send(profileId, notification);
        }
    }

    public void broadcast(Notification notification) {
        subscriptionRepository.findAllSubscribersId()
                .forEach(profileId -> notifyUser(profileId, notification));
    }
}