package com.pixplaze.api.web.service.notifications;

import com.pixplaze.api.web.service.notifications.data.Notification;
import com.pixplaze.api.web.service.notifications.data.NotificationSenderType;

import java.util.List;

public interface NotificationDistributor {

    NotificationSenderType type();

    void send(List<Long> profileIds, Notification notification);

    void send(long userId, Notification notification);
}
