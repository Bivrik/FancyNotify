package net.bivrik.fancynotify.compat.spectrum.notification;

import net.bivrik.fancynotify.gui.notification.FancyNotification;
import net.bivrik.fancynotify.internal.gui.icon.Icon;
import net.bivrik.fancynotify.internal.gui.notification.NotificationGraphics;
import net.bivrik.fancynotify.utility.Color;
import net.bivrik.fancynotify.utility.ResourceLocations;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class UnlockedRecipeNotification extends FancyNotification {
    private static final ResourceLocation BACKGROUND = ResourceLocations.of("notifications/spectrum/recipe");
    private static final int TITLE_COLOR = Color.create(115, 40, 244);
    private static final int MESSAGE_COLOR = Color.create(35, 35, 35);

    private final SoundEvent sound;

    public UnlockedRecipeNotification(Component title, Component message, List<ItemStack> icons, SoundEvent sound) {
        super(title, message);
        setIcon(new UnlockedRecipeIcon(icons, getDurationTicks()));

        this.sound = sound;
    }

    @Override
    public boolean shouldDisplay() {
        return this.filters.isSpectrumUnlockedRecipeNotificationEnabled.get();
    }

    @Override
    public void onShowing() {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0f, 0.6f));
    }

    @Override
    public void onRender(NotificationGraphics graphics) {
        graphics.sprite(BACKGROUND, 0, 0, getWidth(), getHeight());
        graphics.text(getTitle(), getTextLeftPadding(), 7, TITLE_COLOR);
        graphics.multilineText(getMessageLines(), getTextLeftPadding(), 18, MESSAGE_COLOR);
        graphics.icon(getIcon(), 8, getCenterY() - 8);
    }

    private static final class UnlockedRecipeIcon implements Icon {
        private final List<ItemStack> recipeResults;
        private final float durationTicks;

        private float count = 0;

        public UnlockedRecipeIcon(List<ItemStack> recipeResults, float durationTicks) {
            this.recipeResults = recipeResults;
            this.durationTicks = durationTicks;
        }

        @Override
        public void draw(NotificationGraphics graphics, int x, int y) {
            count += 1 / 2.0f;
            int orderedIndex = (int) (count / Math.max(1.0f, durationTicks / recipeResults.size()) % recipeResults.size());
            graphics.unwrap().renderFakeItem(recipeResults.get(orderedIndex), x, y);
        }
    }
}
