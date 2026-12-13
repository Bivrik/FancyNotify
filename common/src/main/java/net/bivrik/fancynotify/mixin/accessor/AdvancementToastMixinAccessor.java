package net.bivrik.fancynotify.mixin.accessor;

import net.bivrik.fancynotify.accessor.AdvancementAccessor;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AdvancementToast.class)
public abstract class AdvancementToastMixinAccessor implements AdvancementAccessor {
    @Accessor("advancement")
    public abstract Advancement getAdvancement();
}
