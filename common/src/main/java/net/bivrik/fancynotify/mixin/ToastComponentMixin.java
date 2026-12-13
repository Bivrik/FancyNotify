package net.bivrik.fancynotify.mixin;

import net.bivrik.fancynotify.FancyNotify;
import net.bivrik.fancynotify.accessor.AdvancementHolderAccessor;
import net.bivrik.fancynotify.core.Constants;
import net.bivrik.fancynotify.core.Log;
import net.bivrik.fancynotify.gui.notification.AdvancementNotification;
import net.bivrik.fancynotify.gui.notification.WrappedToastNotification;
import net.bivrik.fancynotify.internal.gui.notification.NotificationManager;
import net.bivrik.fancynotify.notification.NotificationEngine;
import net.bivrik.fancynotify.platform.Services;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(value = ToastComponent.class, priority = 9000)
public class ToastComponentMixin {
    @Unique
    private static final String PUFFISH_SKILLSMOD_PACKAGE = "net.puffish.skillsmod";
    @Unique
    private static final String SKILLSMOD_SIMPLE_TOAST = "SimpleToast";

    // Entrypoint for simple toasts, like advancements. Other ones,
    // like System Toast and Recipe Toast, are handled through mixins,
    // since they have addOrUpdate() methods, because they are "expandable"
    @Inject(at = @At("HEAD"), method = "addToast", cancellable = true)
    private void onAddedToast(Toast toast, CallbackInfo info) {
        if (toast == null) {
            info.cancel();
            Log.warn("Received null toast in Toast Component, ignored. It's probably intentional, depending on whether the notification was shown or completely ignored");
            return;
        }

        FancyNotify fancyNotify = FancyNotify.getInstance();
        NotificationManager notificationManager = fancyNotify.getNotificationManager();
        if (notificationManager == null) {
            Log.info("Notification Manager is null. Using vanilla toast system for {}", toast.getClass().getSimpleName());
            return;
        }

        // They are already handled, but since some mods could do
        // new SystemToast(), avoiding static methods, we catch
        // them here to prevent from duplication
        if (toast instanceof SystemToast) {
            info.cancel();
            return;
        }

        // Handles advancement toasts
        if (toast instanceof AdvancementToast) {
            Optional<DisplayInfo> optionalDisplay = ((AdvancementHolderAccessor) toast).getAdvancementHolder().value().display();
            optionalDisplay.ifPresent(display -> {
                AdvancementNotification notification = new AdvancementNotification(display.getTitle(), display.getType(), display.getIcon());
                FancyNotify.getInstance().getNotificationManager().add(notification);
            });
            info.cancel();
            return;
        }

        // Handles toasts from Spectrum
        if (Services.PLATFORM.isModLoaded(Constants.SPECTRUM_ID)) {
            if (Services.SPECTRUM.tryHandleMessageToast(toast, notificationManager)
                    || Services.SPECTRUM.tryHandleRevelationToast(toast, notificationManager)
                    || Services.SPECTRUM.tryHandleUnlockedRecipeToast(toast, notificationManager)) {
                info.cancel();
                return;
            }
        }

        // Handles toasts from Field Guide
        if (Services.PLATFORM.isModLoaded(Constants.FIELD_GUIDE_ID)) {
            if (Services.FIELD_GUIDE.tryHandleToast(toast, notificationManager)) {
                info.cancel();
                return;
            }
        }

        // Disables wrapped toast from Skills Mod
        if (Services.PLATFORM.isModLoaded(Constants.PUFFERFISHS_SKILLS)) {
            Class<? extends Toast> toastClass = toast.getClass();
            if (toastClass.getName().startsWith(PUFFISH_SKILLSMOD_PACKAGE)
                    && toastClass.getSimpleName().equals(SKILLSMOD_SIMPLE_TOAST)) {
                info.cancel();
                return;
            }
        }

        Log.info("Registered unsupported toast: {}!", toast.getClass().getSimpleName());

        // Default wrapper for any unsupported toast
        if (fancyNotify.getConfigManager().getFiltersConfig().shouldUnsupportedToastsBeWrapped.get()) {
            WrappedToastNotification wrappedToast = new WrappedToastNotification(toast, (ToastComponent) (Object) this);
            notificationManager.add(wrappedToast);
            Log.info("Using wrapping system to display unsupported toast");
            info.cancel();
            return;
        }

        Log.info("Using vanilla system to display unsupported toast");
    }

    // Clears all the toasts and notifications when leaving world
    @Inject(at = @At("HEAD"), method = "clear")
    private void onCleared(CallbackInfo info) {
        NotificationEngine engine = FancyNotify.getInstance().getNotificationEngine();
        if (engine != null) {
            engine.clear();
        }
    }

    @Inject(at = @At("HEAD"), method = "render")
    private void onRendered(GuiGraphics guiGraphics, CallbackInfo info) {
        NotificationEngine engine = FancyNotify.getInstance().getNotificationEngine();
        if (engine != null) {
            engine.update();
            engine.render(guiGraphics);
        }
    }

    @Inject(at = @At("HEAD"), method = "getToast", cancellable = true)
    private <T extends Toast> void onGotToast(Class<T> toastClass, Object token, CallbackInfoReturnable<T> infoReturnable) {
        NotificationEngine engine = FancyNotify.getInstance().getNotificationEngine();
        if (engine != null) {
            infoReturnable.setReturnValue(engine.findWrappedToast(toastClass, token));
        }
    }
}
