package net.bivrik.fancynotify.gui.notification;

import net.bivrik.fancynotify.api.gui.notification.NotificationContext;
import net.bivrik.fancynotify.api.gui.notification.NotificationGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;

public class WrappedToastNotification extends FancyNotification {
    private static final Component EMPTY_COMPONENT = Component.empty();
    private static final int KEEP_ALIVE_TICKS = 10;

    private final Toast toast;
    private final ToastComponent toastComponent;

    private float timeTicks;
    private float durationTicks;
    private boolean isHidden;

    public WrappedToastNotification(Toast toast, ToastComponent toastComponent) {
        super(EMPTY_COMPONENT, EMPTY_COMPONENT);

        this.toast = toast;
        this.toastComponent = toastComponent;
    }

    @Override
    public int getWidth() {
        return toast.width();
    }

    @Override
    public int getHeight() {
        return toast.height();
    }

    public Toast getToast() {
        return toast;
    }

    @Override
    public int getDurationTicks() {
        return (int) (isHidden ? durationTicks : (timeTicks + 1) * 2);
    }

    @Override
    protected void onUpdate(NotificationContext context) {
        timeTicks = context.getElapsedTicks();
    }

    @Override
    protected void onRender(NotificationGraphics graphics) {
        var toastVisibility = toast.render(graphics.unwrap(), toastComponent, (long) (timeTicks * 50));
        if (toastVisibility == Toast.Visibility.HIDE && !isHidden) {
            durationTicks = timeTicks + KEEP_ALIVE_TICKS;
            isHidden = true;
        }
    }
}
