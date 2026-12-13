package net.bivrik.fancynotify.gui.notification;

import net.bivrik.fancynotify.FancyNotify;
import net.bivrik.fancynotify.internal.gui.icon.Icon;
import net.bivrik.fancynotify.internal.gui.notification.NotificationContext;
import net.bivrik.fancynotify.internal.gui.notification.NotificationGraphics;
import net.bivrik.fancynotify.particle.Particle2DSetup;
import net.bivrik.fancynotify.utility.Color;
import net.bivrik.fancynotify.utility.Components;
import net.bivrik.fancynotify.utility.ResourceLocations;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

public class DayCounterNotification extends FancyNotification {
    private static final String TITLE_PATH = "gui.day_counter.title";
    private static final String MESSAGE_PATH = "gui.day_counter.message";
    private static final ResourceLocation ICON = ResourceLocations.of("textures/gui/icons/clock.png");
    private static final int TITLE_COLOR = Color.create(0, 255, 255);

    private boolean isCelebrated;

    public DayCounterNotification(int dayCount) {
        super(Components.randomized(TITLE_PATH, 4), Components.randomized(MESSAGE_PATH, 3, dayCount));
        setIcon(new AnimatedIcon(ICON, 20, 20, 4));
    }

    @Override
    public boolean shouldDisplay() {
        return this.filters.isDayCounterNotificationEnabled.get();
    }

    @Override
    public int getDurationTicks() {
        return 200;
    }

    @Override
    protected void onUpdate(NotificationContext context) {
        if (!isCelebrated && context.getElapsedTicks() >= context.getAnimationDurationTicks() * 0.4f) {
            isCelebrated = true;

            SoundManager soundManager = this.minecraft.getSoundManager();
            soundManager.play(SimpleSoundInstance.forUI(SoundEvents.FIREWORK_ROCKET_BLAST, 1.0f, 0.8f));
            soundManager.play(SimpleSoundInstance.forUI(SoundEvents.FIREWORK_ROCKET_TWINKLE, 1.0f, 0.9f));

            Particle2DSetup setup = new Particle2DSetup.Builder(80, context.getGlobalX() + getCenterX(), context.getGlobalY() + getHeight() - 5)
                    .spreadX(getWidth() / 3.0f).spreadY(5)
                    .startRotation(-90).spreadStartRotation(90)
                    .endRotation(90).spreadEndRotation(90)
                    .angle(-90).spreadAngle(45)
                    .speed(1.6f).spreadSpeed(1.5f)
                    .movementFriction(0.03f)
                    .color(TITLE_COLOR)
                    .build();

            FancyNotify.getInstance().getParticleEngine().spawn(setup, 36);
        }
    }

    @Override
    public void onRender(NotificationGraphics graphics) {
        graphics.sprite(BACKGROUNDS, 0, 0, getWidth(), getHeight(), 4, 128, 32, 128, 64);
        graphics.text(getTitle(), getTextLeftPadding(), 7, TITLE_COLOR);
        graphics.multilineText(getMessageLines(), getTextLeftPadding(), 18, -1);
        graphics.icon(getIcon(), 6, getCenterY() - 10);
    }

    private record AnimatedIcon(ResourceLocation id, int width, int height, int frameCount) implements Icon {
        @Override
        public void draw(NotificationGraphics graphics, int x, int y) {
            int animationTiming = (int) ((System.currentTimeMillis() / 250 % frameCount) * height);
            graphics.texture(id, x, y, width, height, width, height * frameCount, 0, animationTiming);
        }
    }
}
