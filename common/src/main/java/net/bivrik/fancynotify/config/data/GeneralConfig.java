package net.bivrik.fancynotify.config.data;

import net.bivrik.fancynotify.FancyNotify;
import net.bivrik.fancynotify.config.ConfigManager;
import net.bivrik.fancynotify.config.ListenerRegistrar;
import net.bivrik.fancynotify.config.Setting;
import net.bivrik.fancynotify.eventbus.event.NotificationWidthChangedEvent;
import net.bivrik.fancynotify.notification.animation.NotificationAnimator;
import net.bivrik.fancynotify.notification.animation.QuirkyAnimator;
import net.bivrik.fancynotify.notification.animation.TopDownAnimator;
import net.bivrik.fancynotify.notification.animation.VanillaAnimator;
import net.bivrik.fancynotify.utility.Components;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class GeneralConfig extends Config implements ListenerRegistrar {
    private static final String GENERAL_CONFIG_PATH = ConfigManager.CONFIG_FOLDER_PATH + "general.json";

    public GeneralConfig() {
        super(GENERAL_CONFIG_PATH);
    }

    @Override
    public void registerListeners() {
        notificationsWidth.setListener(newValue -> FancyNotify.EVENT_BUS.send(new NotificationWidthChangedEvent(newValue)));
    }

    public Setting<Float> notificationsTransparency = new Setting<>(1.0f);
    public Setting<Integer> padding = new Setting<>(2);
    public Setting<Integer> maxAmount = new Setting<>(4);
    public Setting<Integer> notificationsWidth = new Setting<>(160);
    public Setting<Orientation> orientation = new Setting<>(Orientation.VERTICAL);
    public Setting<Anchor> anchor = new Setting<>(Anchor.TOP_RIGHT);
    public Setting<Integer> intervalDays = new Setting<>(10);
    public Setting<Animation> animation = new Setting<>(Animation.VANILLA);
    public Setting<Integer> animationDuration = new Setting<>(15);
    public Setting<Boolean> particlesEnabled = new Setting<>(true);
    public Setting<Boolean> debug = new Setting<>(false);

    public enum Orientation {
        VERTICAL("vertical"),
        HORIZONTAL("horizontal");

        private final Component displayName;

        Orientation(String name) {
            this.displayName = Components.of("gui.orientation." + name);
        }

        public Component getDisplayName() {
            return displayName;
        }
    }

    public enum Anchor {
        TOP_LEFT("top_left", true, true),
        TOP_RIGHT("top_right", false, true),
        BOTTOM_LEFT("bottom_left", true, false),
        BOTTOM_RIGHT("bottom_right", false, false);

        private final Component displayName;
        private final boolean isLeft;
        private final boolean isTop;

        Anchor(String name, boolean isLeft, boolean isTop) {
            this.displayName = Components.of("gui.anchor." + name);
            this.isLeft = isLeft;
            this.isTop = isTop;
        }

        public Component getDisplayName() {
            return displayName;
        }

        public boolean isLeft() {
            return isLeft;
        }

        public boolean isTop() {
            return isTop;
        }
    }

    public enum Animation {
        VANILLA("vanilla", VanillaAnimator::new),
        TOP_DOWN("top_down", TopDownAnimator::new),
        QUIRKY("quirky", QuirkyAnimator::new);

        private final Component displayName;
        private final Supplier<NotificationAnimator> animatorSupplier;

        Animation(String name, Supplier<NotificationAnimator> animatorSupplier) {
            this.displayName = Components.of("gui.animation." + name);
            this.animatorSupplier = animatorSupplier;
        }

        public Component getDisplayName() {
            return displayName;
        }

        public NotificationAnimator getAnimator() {
            return animatorSupplier.get();
        }
    }

    @Override
    public String toString() {
        return getBaseToStringBuilder()
                .append("notificationsTransparency", notificationsTransparency.get())
                .append("padding", padding.get())
                .append("maxAmount", maxAmount.get())
                .append("notificationsWidth", notificationsWidth.get())
                .append("orientation", orientation.get())
                .append("anchor", anchor.get())
                .append("intervalDays", intervalDays.get())
                .append("animation", animation.get())
                .append("animationDurationTicks", animationDuration.get())
                .append("particlesEnabled", particlesEnabled.get())
                .append("debug", debug.get())
                .toString();
    }
}
