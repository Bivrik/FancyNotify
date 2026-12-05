package net.bivrik.fancynotify.utility;

import net.bivrik.fancynotify.core.Constants;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.concurrent.ThreadLocalRandom;

public final class Components {
    private Components() {}

    public static Component of(String path, Object... args) {
        return Component.translatable(Constants.MOD_ID + "." + path, args);
    }

    public static Component of(String path) {
        return of(path, TranslatableContents.NO_ARGS);
    }

    public static Component randomized(String path, int bound, Object... args) {
        int randomIndex = ThreadLocalRandom.current().nextInt(bound);
        return Component.translatable(Constants.MOD_ID + "." + path + "." + randomIndex, args);
    }

    public static Component randomized(String path, int bound) {
        return randomized(path, bound, TranslatableContents.NO_ARGS);
    }
}
