package net.bivrik.fancynotify.gui.notification;

import net.bivrik.fancynotify.internal.gui.icon.SpriteIcon;
import net.bivrik.fancynotify.internal.gui.notification.Notification;
import net.bivrik.fancynotify.internal.gui.notification.NotificationGraphics;
import net.bivrik.fancynotify.utility.Color;
import net.bivrik.fancynotify.utility.ResourceLocations;
import net.bivrik.fancynotify.weather.WeatherType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class WeatherNotification extends FancyExpandableNotification {
    private static final ResourceLocation BACKGROUND = ResourceLocations.of("notifications/weather");
    private static final Component MESSAGE = Component.empty();
    private static final int TITLE_COLOR = Color.create(174, 203, 255);

    public WeatherNotification(WeatherType weather) {
        super(weather.getDisplayName(), MESSAGE);
        setIcon(new SpriteIcon(weather.getIcon(), 20, 20));
    }

    @Override
    public boolean shouldDisplay() {
        return this.filters.isWeatherNotificationEnabled.get();
    }

    @Override
    public void expand(Notification expansion) {
        WeatherNotification other = (WeatherNotification) expansion;

        setDisplay(other.getTitle(), MESSAGE);
        setIcon(other.getIcon());
    }

    @Override
    public void onRender(NotificationGraphics graphics) {
        graphics.sprite(BACKGROUND, 0, 0, getWidth(), getHeight());
        graphics.text(getTitle(), getTextLeftPadding(), 8, TITLE_COLOR);
        graphics.icon(getIcon(), 5, 1);
    }
}
