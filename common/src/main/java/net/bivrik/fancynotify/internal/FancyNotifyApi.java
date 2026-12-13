package net.bivrik.fancynotify.internal;

import net.bivrik.fancynotify.internal.gui.notification.NotificationManager;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public final class FancyNotifyApi {
    private FancyNotifyApi() {}

    private static NotificationManager notificationManagerInstance;

    public static void setNotificationManager(NotificationManager notificationManager) {
        if (notificationManagerInstance != null) {
            throw new IllegalStateException("Notification Manager is already set!");
        }
        notificationManagerInstance = notificationManager;
    }

    public static NotificationManager getNotificationManager() {
        if (notificationManagerInstance == null) {
            throw new IllegalStateException("Notification Manager is null. You cannot access it this soon");
        }
        return notificationManagerInstance;
    }
}
