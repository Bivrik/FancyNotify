package net.bivrik.fancynotify.internal.gui.notification;

import org.jetbrains.annotations.ApiStatus;

import java.util.Objects;

@ApiStatus.Experimental
public final class NotificationIdentifier {
    public static final NotificationIdentifier NONE = of("fancynotify", "none");

    private final String namespace;
    private final String id;

    private NotificationIdentifier(String namespace, String id) {
        this.namespace = namespace;
        this.id = id;
    }

    public static NotificationIdentifier of(String namespace, String id) {
        return new NotificationIdentifier(namespace, id);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof NotificationIdentifier other)) {
            return false;
        }

        return namespace.equals(other.namespace) && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(namespace, id);
    }

    @Override
    public String toString() {
        return namespace + ":" + id;
    }
}
