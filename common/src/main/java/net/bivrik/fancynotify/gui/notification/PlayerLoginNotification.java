package net.bivrik.fancynotify.gui.notification;

import com.mojang.blaze3d.systems.RenderSystem;
import net.bivrik.fancynotify.internal.gui.icon.Icon;
import net.bivrik.fancynotify.internal.gui.notification.NotificationGraphics;
import net.bivrik.fancynotify.utility.Color;
import net.bivrik.fancynotify.utility.Components;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public class PlayerLoginNotification extends FancyNotification {
    private static final Component MESSAGE = Components.of("gui.player_login.message");
    private static final int TITLE_COLOR = Color.YELLOW;

    public PlayerLoginNotification(String playerName, Supplier<ResourceLocation> skinGetter, boolean hasHat) {
        super(Component.literal(playerName), MESSAGE);
        setIcon(new PlayerHeadIcon(skinGetter, hasHat));
    }

    @Override
    public boolean shouldDisplay() {
        return this.filters.isLoginPlayerNotificationEnabled.get();
    }

    @Override
    public void onRender(NotificationGraphics graphics) {
        graphics.sprite(BACKGROUNDS, 0, 0, getWidth(), getHeight(), 4, 128, 32, 128, 0);
        graphics.text(getTitle(), getTextLeftPadding(), 7, TITLE_COLOR);
        graphics.multilineText(getMessageLines(), getTextLeftPadding(), 18, -1);
        graphics.icon(getIcon(), 8, 8);
    }

    private record PlayerHeadIcon(Supplier<ResourceLocation> id, boolean hasHat) implements Icon {
        @Override
        public void draw(NotificationGraphics graphics, int x, int y) {
            ResourceLocation skin = id.get();
            graphics.texture(skin, x, y, 16, 16, 64, 64, 8, 8, 8, 8);
            if (hasHat) {
                RenderSystem.enableBlend();
                graphics.texture(skin, x - 1, y - 1, 18, 18, 64, 64, 40, 8, 8, 8);
                RenderSystem.disableBlend();
            }
        }
    }
}