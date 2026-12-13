package net.bivrik.fancynotify;

import net.bivrik.fancynotify.core.ConfigScreenProvider;
import net.bivrik.fancynotify.core.Constants;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class ForgePlatform {
    public ForgePlatform() {
        FancyNotify.getInstance().onModInit();

        ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(ConfigScreenProvider::getScreen)
        );
    }
}
