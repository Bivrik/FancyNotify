package net.bivrik.fancynotify.internal.gui.icon;

import net.bivrik.fancynotify.internal.gui.notification.NotificationGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public record SpriteIcon(ResourceLocation id, int width, int height) implements Icon {
    @Override
    public void draw(NotificationGraphics graphics, int x, int y) {
        graphics.texture(id, x, y, width, height, width, height);
    }
}
