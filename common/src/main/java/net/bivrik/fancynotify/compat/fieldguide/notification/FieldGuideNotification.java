package net.bivrik.fancynotify.compat.fieldguide.notification;

import net.bivrik.fancynotify.gui.notification.FancyNotification;
import net.bivrik.fancynotify.internal.gui.icon.Icon;
import net.bivrik.fancynotify.internal.gui.notification.NotificationGraphics;
import net.minecraft.network.chat.Component;

public class FieldGuideNotification extends FancyNotification {
    private static final Component MESSAGE = Component.translatable("fieldguide.toast.discovered");
    private static final int MESSAGE_COLOR = 11504732;

    private final int titleColor;

    public FieldGuideNotification(Component title, int titleColor, Icon icon) {
        super(title, MESSAGE);
        setIcon(icon);

        this.titleColor = titleColor;
    }

    @Override
    public boolean shouldDisplay() {
        return this.filters.isFieldGuideNotificationEnabled.get();
    }

    @Override
    public void onRender(NotificationGraphics graphics) {
        graphics.sprite(COMPATIBILITIES, 0, 0, getWidth(), getHeight(), 4, 128, 32, 0, 64);
        graphics.text(getTitle(), getTextLeftPadding(), 7, titleColor);
        graphics.multilineText(getMessageLines(), getTextLeftPadding(), 16, MESSAGE_COLOR);
        graphics.icon(getIcon(), 16, 17);
    }
}
