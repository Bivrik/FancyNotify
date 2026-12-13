package net.bivrik.fancynotify.notification.animation;

import net.minecraft.util.Mth;

public class Keyframe {
    public static float getProgress(float elapsedTicks, float startPositionTicks, float durationTicks) {
        return Mth.clamp((elapsedTicks - startPositionTicks) / durationTicks, 0.0f, 1.0f);
    }

    public static boolean isActive(float progress) {
        return progress >= 0.0f && progress < 1.0f;
    }
}
