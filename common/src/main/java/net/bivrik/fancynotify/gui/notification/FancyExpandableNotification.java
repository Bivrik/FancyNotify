package net.bivrik.fancynotify.gui.notification;

import net.bivrik.fancynotify.FancyNotify;
import net.bivrik.fancynotify.config.data.FiltersConfig;
import net.bivrik.fancynotify.internal.gui.notification.ExpandableNotification;
import net.bivrik.fancynotify.utility.ResourceLocations;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public abstract class FancyExpandableNotification extends ExpandableNotification {
    protected static final ResourceLocation BACKGROUNDS = ResourceLocations.of("textures/gui/notifications.png");

    protected final FiltersConfig filters;

    protected FancyExpandableNotification(Component title, Component message) {
        super(title, message);

        this.filters = FancyNotify.getInstance().getConfigManager().getFiltersConfig();
    }
}
