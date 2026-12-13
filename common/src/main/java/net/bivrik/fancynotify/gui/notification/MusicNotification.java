package net.bivrik.fancynotify.gui.notification;

import net.bivrik.fancynotify.internal.gui.icon.Icon;
import net.bivrik.fancynotify.internal.gui.notification.NotificationGraphics;
import net.bivrik.fancynotify.utility.Color;
import net.bivrik.fancynotify.utility.ResourceLocations;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class MusicNotification extends FancyNotification {
    private static final ResourceLocation ICON = ResourceLocations.of("textures/gui/icons/music.png");
    private static final int TITLE_COLOR = Color.CYAN;

    public MusicNotification(Component title, Component message) {
        super(title, message);
        setIcon(new AnimatedIcon(ICON, 21, 21, 5));
    }

    @Override
    public boolean shouldDisplay() {
        return this.filters.isMusicNotificationEnabled.get();
    }

    @Override
    public void onRender(NotificationGraphics graphics) {
        graphics.sprite(BACKGROUNDS, 0, 0, getWidth(), getHeight(), 4, 128, 32, 128, 32);
        graphics.text(getTitle(), getTextLeftPadding(), 7, TITLE_COLOR);
        graphics.multilineText(getMessageLines(), getTextLeftPadding(), 18, -1);
        graphics.icon(getIcon(), 4, getCenterY() - 10);
    }

    private record AnimatedIcon(ResourceLocation id, int width, int height, int frameCount) implements Icon {
        @Override
        public void draw(NotificationGraphics graphics, int x, int y) {
            int animationTiming = (int) ((System.currentTimeMillis() / 250 % frameCount) * height);
            graphics.texture(id, x, y, width, height, width, height * frameCount, 0, animationTiming);
        }
    }
}
