package net.bivrik.fancynotify.notification;

import com.mojang.blaze3d.vertex.PoseStack;
import net.bivrik.fancynotify.config.ConfigManager;
import net.bivrik.fancynotify.config.data.GeneralConfig;
import net.bivrik.fancynotify.core.Log;
import net.bivrik.fancynotify.gui.notification.WrappedToastNotification;
import net.bivrik.fancynotify.internal.gui.notification.ExpandableNotification;
import net.bivrik.fancynotify.internal.gui.notification.Notification;
import net.bivrik.fancynotify.internal.gui.notification.NotificationIdentifier;
import net.bivrik.fancynotify.notification.animation.Easing;
import net.bivrik.fancynotify.notification.animation.Keyframe;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class NotificationEngineImpl implements NotificationEngine {
    private final Minecraft minecraft;
    private final ConfigManager configManager;
    private final GeneralConfig config;
    private final DeltaTracker deltaTracker;

    private final List<NotificationEntry> allEntries = new ArrayList<>();
    private final Deque<NotificationEntry> entryQueue = new ArrayDeque<>();
    private final List<NotificationEntryHolder> showingHolders = new ArrayList<>();

    public NotificationEngineImpl(Minecraft minecraft, ConfigManager configManager) {
        this.minecraft = minecraft;
        this.configManager = configManager;
        this.config = configManager.getGeneralConfig();
        this.deltaTracker = minecraft.getTimer();
    }

    @Override
    public void add(Notification notification) {
        if (!notification.shouldDisplay()) {
            return;
        }
        String notificationClassName = notification.getClass().getSimpleName();

        for (NotificationEntry entry : allEntries) {
            if (entry.tryMerge(notification)) {
                Log.info("Expanded {} ({})", notificationClassName, notification.getId());
                return;
            }
        }

        NotificationEntry entry = notification instanceof ExpandableNotification expandable
                ? new ExpandableNotificationEntry(expandable, minecraft, configManager)
                : new NotificationEntry(notification, minecraft, configManager);

        allEntries.add(entry);

        if (isShowingListFull()) {
            entryQueue.add(entry);
            Log.info("Added new {} ({}) to queue", notificationClassName, notification.getId());
        } else {
            showingHolders.add(computeEntryHolder(entry));
            Log.info("Showing new {} ({})", notificationClassName, notification.getId());
        }
    }

    @Override
    public void clear() {
        allEntries.clear();
        entryQueue.clear();
        showingHolders.clear();
    }

    // Used Minecraft's method of finding matching toasts
    @Override
    public <T extends Toast> T findWrappedToast(Class<T> toastClass, Object token) {
        for (var entry : allEntries) {
            if (entry.getContent() instanceof WrappedToastNotification wrappedToast) {
                Toast toast = wrappedToast.getToast();
                if (toastClass.isAssignableFrom(toast.getClass()) && token.equals(toast.getToken())) {
                    //noinspection unchecked
                    return (T) toast;
                }
            }
        }

        return null;
    }

    private boolean isShowingListFull() {
        return showingHolders.size() >= config.maxAmount.get();
    }

    @Override
    public boolean isEmpty() {
        return allEntries.isEmpty();
    }

    private void arrangeNotifications() {
        GeneralConfig.Anchor anchor = config.anchor.get();
        boolean isVertical = config.orientation.get() == GeneralConfig.Orientation.VERTICAL;
        int padding = config.padding.get();

        int x = 0;
        int y = 0;

        for (var holder : showingHolders) {
            var holderEntry = holder.getNotificationEntry();
            int width = holderEntry.getWidth();
            int height = holderEntry.getHeight();

            int offsetX = anchor.isLeft() ? (isVertical ? 0 : -width) : (isVertical ? -width : 0);
            int offsetY = anchor.isTop() ? (isVertical ? -height : 0) : (isVertical ? 0 : -height);

            x += isVertical ? 0 : (anchor.isLeft() ? width : -width);
            y += isVertical ? (anchor.isTop() ? height : -height) : 0;

            holder.setOffsetX(x + offsetX);
            holder.setOffsetY(y + offsetY);

            if (isVertical) {
                y += anchor.isTop() ? padding : -padding;
            } else {
                x += anchor.isLeft() ? padding : -padding;
            }
        }
    }

    // Why is it so much conditions I need to change this BRO :sob:
    private NotificationEntryHolder computeEntryHolder(NotificationEntry entry) {
        GeneralConfig.Anchor anchor = config.anchor.get();
        boolean isVertical = config.orientation.get() == GeneralConfig.Orientation.VERTICAL;
        int padding = config.padding.get();

        int x = 0;
        int y = 0;

        for (var holder : showingHolders) {
            var holderEntry = holder.getNotificationEntry();
            int width = holderEntry.getWidth();
            int height = holderEntry.getHeight();

            x += isVertical ? 0 : (anchor.isLeft() ? width : -width);
            y += isVertical ? (anchor.isTop() ? height : -height) : 0;

            if (isVertical) {
                y += anchor.isTop() ? padding : -padding;
            } else {
                x += anchor.isLeft() ? padding : -padding;
            }
        }

        int width = entry.getWidth();
        int height = entry.getHeight();

        int posX;
        int posY;

        if (isVertical) {
            posX = anchor.isLeft() ? 0 : -width;
            posY = anchor.isTop() ? y : y - height;
        } else {
            posX = anchor.isLeft() ? x : x - width;
            posY = anchor.isTop() ? 0 : -height;
        }

        return new NotificationEntryHolder(entry, posX, posY);
    }

    @Override
    public void update() {
        if (!showingHolders.isEmpty()) {
            float realtimeDeltaTicks = deltaTracker.getRealtimeDeltaTicks();

            GeneralConfig.Anchor anchor = config.anchor.get();
            int padding = config.padding.get();
            float anchorX = anchor.isLeft() ? padding : minecraft.getWindow().getGuiScaledWidth() - padding;
            float anchorY = anchor.isTop() ? padding : minecraft.getWindow().getGuiScaledHeight() - padding;

            for (var iterator = showingHolders.iterator(); iterator.hasNext();) {
                var nextHolder = iterator.next();

                NotificationEntry entry = nextHolder.getNotificationEntry();
                if (entry.shouldRemove()) {
                    iterator.remove();
                    allEntries.remove(entry);
                    Log.info("Removed {} ({})", entry.getContent().getClass().getSimpleName(), entry.getContent().getId());
                    continue;
                }

                nextHolder.update(realtimeDeltaTicks, anchorX, anchorY);
            }

            arrangeNotifications();
        }

        while (!entryQueue.isEmpty() && !isShowingListFull()) {
            NotificationEntry nextEntry = entryQueue.pollFirst();
            if (nextEntry != null) {
                showingHolders.add(computeEntryHolder(nextEntry));
                Log.info("Showing next " + nextEntry.getClass().getSimpleName());
            }
        }
    }

    @Override
    public void remove(Class<? extends Notification> notificationClass, NotificationIdentifier id) {
        for (NotificationEntry entry : allEntries) {
            Notification content = entry.getContent();
            if (content.getClass() != notificationClass || !id.equals(content.getId())) {
                continue;
            }

            if (entryQueue.remove(entry)) {
                allEntries.remove(entry);
            } else {
                entry.forceHide();
            }

            return;
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics) {
        if (showingHolders.isEmpty() || minecraft.options.hideGui) {
            return;
        }

        PoseStack stack = guiGraphics.pose();
        stack.pushPose();

        if (config.debug.get()) {
            debugOverlay(guiGraphics, stack);
        } else {
            GeneralConfig.Anchor anchor = config.anchor.get();
            int padding = config.padding.get();
            int anchorX = anchor.isLeft() ? padding : guiGraphics.guiWidth() - padding;
            int anchorY = anchor.isTop() ? padding : guiGraphics.guiHeight() - padding;
            stack.translate(anchorX, anchorY, 800);
        }

        for (var holder : showingHolders) {
            holder.render(guiGraphics);
        }

        stack.popPose();
    }

    private void debugOverlay(GuiGraphics guiGraphics, PoseStack stack) {
        stack.translate(guiGraphics.guiWidth() / 2.0, guiGraphics.guiHeight() / 2.0, 800);

        guiGraphics.fill(-500, 0, 500, 1, -58254424);
        guiGraphics.fill(0, -500, 1, 500, -58254424);

        guiGraphics.fill(-500, -1, 500, 0, -812254424);
        guiGraphics.fill(-1, -500, 0, 500, -812254424);

        guiGraphics.drawString(minecraft.font, "(-1, 1)", -37, 6, -1);
        guiGraphics.drawString(minecraft.font, "(1, -1)", 6, -13, -1);
        guiGraphics.drawString(minecraft.font, "(0, 0)", -13, -3, -1);
    }

    private final static class NotificationEntryHolder {
        private final static int ANIMATION_DURATION = 20;

        private final NotificationEntry entry;

        private float offsetX;
        private float fromX;
        private float toX;
        private float xMoveStartTicks;

        private float offsetY;
        private float fromY;
        private float toY;
        private float yMoveStartTicks;

        private float elapsedTicks;

        public NotificationEntryHolder(NotificationEntry entry, float offsetX, float offsetY) {
            this.entry = entry;

            this.offsetX = offsetX;
            this.toX = offsetX;
            this.offsetY = offsetY;
            this.toY = offsetY;
        }

        public NotificationEntry getNotificationEntry() {
            return entry;
        }

        public void setOffsetX(float newOffset) {
            if (newOffset != toX) {
                fromX = this.offsetX;
                toX = newOffset;
                xMoveStartTicks = elapsedTicks;
            }
        }

        public void setOffsetY(float newOffset) {
            if (newOffset != toY) {
                fromY = this.offsetY;
                toY = newOffset;
                yMoveStartTicks = elapsedTicks;
            }
        }

        public void update(float realtimeDeltaTicks, float anchorX, float anchorY) {
            elapsedTicks += realtimeDeltaTicks;

            if (offsetX != toX) {
                offsetX = Easing.QUART_EASE_OUT.lerp(fromX, toX, Keyframe.getProgress(elapsedTicks, xMoveStartTicks, ANIMATION_DURATION));
            }
            if (offsetY != toY) {
                offsetY = Easing.QUART_EASE_OUT.lerp(fromY, toY, Keyframe.getProgress(elapsedTicks, yMoveStartTicks, ANIMATION_DURATION));
            }

            entry.update(elapsedTicks, anchorX + offsetX, anchorY + offsetY);
        }

        public void render(GuiGraphics guiGraphics) {
            PoseStack stack = guiGraphics.pose();
            stack.pushPose();
            stack.translate(offsetX, offsetY, 0);
            entry.render(guiGraphics);
            stack.popPose();
        }
    }
}
