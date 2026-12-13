package net.bivrik.fancynotify.notification;

import net.bivrik.fancynotify.config.ConfigManager;
import net.bivrik.fancynotify.internal.gui.notification.ExpandableNotification;
import net.bivrik.fancynotify.internal.gui.notification.Notification;
import net.minecraft.client.Minecraft;

public class ExpandableNotificationEntry extends NotificationEntry {
    private final ExpandableNotification content;

    public ExpandableNotificationEntry(ExpandableNotification content, Minecraft minecraft, ConfigManager configManager) {
        super(content, minecraft, configManager);

        this.content = content;
    }

    @Override
    public boolean tryMerge(Notification other) {
        if (!content.canExpandFrom(other)) {
            return false;
        }

        double durationTicks = getMultipliedDurationTicks() - this.config.animationDuration.get();
        if (getElapsedTicks() - this.offsetTicks < durationTicks) {
            this.offsetTicks = getElapsedTicks();
        }

        content.expand(other);

        return true;
    }
}
