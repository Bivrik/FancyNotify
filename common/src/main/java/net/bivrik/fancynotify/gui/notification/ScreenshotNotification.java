package net.bivrik.fancynotify.gui.notification;

import com.mojang.blaze3d.platform.NativeImage;
import net.bivrik.fancynotify.api.gui.icon.Icon;
import net.bivrik.fancynotify.api.gui.notification.Notification;
import net.bivrik.fancynotify.api.gui.notification.NotificationGraphics;
import net.bivrik.fancynotify.utility.Color;
import net.bivrik.fancynotify.utility.Components;
import net.bivrik.fancynotify.utility.ResourceLocations;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.concurrent.ThreadLocalRandom;

public class ScreenshotNotification extends FancyExpandableNotification {
    private static final ResourceLocation BACKGROUND = ResourceLocations.of("notifications/screenshot");
    private static final ResourceLocation SCREENSHOT_PREVIEW = ResourceLocations.of("screenshot_preview");
    private static final Component TITLE = Components.of("gui.screenshot.title");
    private static final String MESSAGE_PATH = "gui.screenshot";
    private static final int TITLE_COLOR = Color.create(43, 181, 43);

    private final TextureManager textureManager;
    private final DynamicTexture dynamicScreenshotTexture;

    public ScreenshotNotification(NativeImage screenshotImage) {
        super(TITLE, Components.randomized(MESSAGE_PATH, 3));
        setIcon(new ScreenshotIcon(SCREENSHOT_PREVIEW));

        this.textureManager = this.minecraft.getTextureManager();
        this.dynamicScreenshotTexture = new DynamicTexture(screenshotImage);
    }

    @Override
    public boolean shouldDisplay() {
        return this.filters.isScreenshotNotificationEnabled.get();
    }

    @Override
    public int getTextLeftPadding() {
        return super.getTextLeftPadding() + 17;
    }

    @Override
    public void onShowing() {
        textureManager.register(SCREENSHOT_PREVIEW, dynamicScreenshotTexture);
    }

    @Override
    public void onRemoval() {
        textureManager.release(SCREENSHOT_PREVIEW);
        if (dynamicScreenshotTexture != null) {
            dynamicScreenshotTexture.close();
        }
    }

    @Override
    public void expand(Notification expansion) {
        ScreenshotNotification other = (ScreenshotNotification) expansion;

        NativeImage newScreenshotImage = other.dynamicScreenshotTexture.getPixels();
        NativeImage screenshotImage = dynamicScreenshotTexture.getPixels();
        if (newScreenshotImage != null && screenshotImage != null) {
            screenshotImage.copyFrom(newScreenshotImage);
            dynamicScreenshotTexture.upload();
        }
    }

    @Override
    public void onRender(NotificationGraphics graphics) {
        graphics.sprite(BACKGROUND, 0, 0, getWidth(), getHeight());
        graphics.text(getTitle(), getTextLeftPadding(), 7, TITLE_COLOR);
        graphics.multilineText(getMessageLines(), getTextLeftPadding(), 18, -1);
        graphics.icon(getIcon(), 5, getCenterY() - 11);
    }

    private record ScreenshotIcon(ResourceLocation id) implements Icon {
        @Override
        public void draw(NotificationGraphics graphics, int x, int y) {
            int width = 38;
            int height = 22;
            int scaledWidth = width * 4;
            int scaledHeight = height * 4;
            graphics.texture(id,
                    x, y, width, height,
                    scaledWidth, scaledHeight,
                    (scaledWidth - width) / 2, (scaledHeight - height) / 2);
        }
    }
}
