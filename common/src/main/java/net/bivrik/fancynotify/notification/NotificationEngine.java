package net.bivrik.fancynotify.notification;

import net.bivrik.fancynotify.internal.gui.notification.NotificationManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;

public interface NotificationEngine extends NotificationManager {

    void update();

    void render(GuiGraphics guiGraphics);

    <T extends Toast> T findWrappedToast(Class<T> toastClass, Object token);
}
