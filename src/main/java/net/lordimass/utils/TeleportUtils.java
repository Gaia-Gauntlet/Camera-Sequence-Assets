package net.lordimass.utils;

import com.hypixel.hytale.builtin.teleport.components.TeleportHistory;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

import javax.annotation.Nonnull;
import java.util.Deque;

import static com.hypixel.hytale.server.core.Message.translation;

public final class TeleportUtils {

    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    // Both pulled from TeleportHistory since they're private there.
    private static final Message MESSAGE_COMMANDS_TELEPORT_NOT_FURTHER = translation("server.commands.teleport.notFurther");
    private static final Message MESSAGE_COMMANDS_TELEPORT_NOT_FURTHER_BACK = translation("server.commands.teleport.notFurtherBack");

    private TeleportUtils() {}

    /**
     * Helper method to perform teleportation in the specified direction. Sends messages in the
     * console instead of directly to the player as the built-in method does.
     *
     * @param store     The entity store of the associated player entity.
     * @param ref       The entity reference of the associated player entity.
     * @param from      The deque to pop waypoints from.
     * @param to        The deque to push waypoints to.
     * @param count     The number of steps to move in the history.
     * @param isForward Whether the movement is forward in history.
     */
    public static void go(@Nonnull final Store<EntityStore> store,
                          @Nonnull final Ref<EntityStore> ref,
                          @Nonnull final Deque<TeleportHistory.Waypoint> from,
                          @Nonnull final Deque<TeleportHistory.Waypoint> to,
                          final int count,
                          final boolean isForward) {
        if (count <= 0) throw new IllegalArgumentException(String.valueOf(count));

        final var playerRef = store.getComponent(ref, PlayerRef.getComponentType());
        assert playerRef != null;

        final var universe = Universe.get();
        TeleportHistory.Waypoint point = null;
        World targetWorld = null;
        int steps = 0;

        while (steps < count) {
            if (from.isEmpty()) {
                if (point == null) {
                    LOGGER.atWarning().log(isForward
                        ? MESSAGE_COMMANDS_TELEPORT_NOT_FURTHER.getAnsiMessage()
                        : MESSAGE_COMMANDS_TELEPORT_NOT_FURTHER_BACK.getAnsiMessage());
                    return;
                }
                break;
            }

            final var candidate = from.pop();
            String candidateWorldName = "";
            try {
                var worldField = TeleportHistory.Waypoint.class.getDeclaredField("world");
                worldField.setAccessible(true);
                candidateWorldName = (String) worldField.get(candidate);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                LOGGER.atSevere().withCause(e).log("Failed to access candidate world name field.");
            }

            World candidateWorld = universe.getWorld(candidateWorldName);
            if (candidateWorld == null) {
                LOGGER.atWarning().log(Message.translation("server.commands.teleport.worldRemoved")
                    .param("name", candidateWorldName)
                    .getAnsiMessage());
                return;
            }

            point = candidate;
            targetWorld = candidateWorld;
            steps++;
        }

        if (point == null) {
            LOGGER.atWarning().log(isForward
                ? MESSAGE_COMMANDS_TELEPORT_NOT_FURTHER.getAnsiMessage()
                : MESSAGE_COMMANDS_TELEPORT_NOT_FURTHER_BACK.getAnsiMessage());
            return;
        }

        Vector3d position;
        Rotation3f rotation;
        String message;
        try {
            var positionField = TeleportHistory.Waypoint.class.getDeclaredField("position");
            var rotationField = TeleportHistory.Waypoint.class.getDeclaredField("rotation");
            var messageField = TeleportHistory.Waypoint.class.getDeclaredField("message");
            positionField.setAccessible(true);
            rotationField.setAccessible(true);
            messageField.setAccessible(true);
            position = (Vector3d) positionField.get(point);
            rotation = (Rotation3f) rotationField.get(point);
            message = (String) messageField.get(point);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            LOGGER.atSevere().withCause(e)
                .log("Failed to access candidate position, rotation, or message field.");
            return;
        }

        final var currentWorld = store.getExternalData().getWorld();
        final var currentTransform = store.getComponent(ref, TransformComponent.getComponentType());
        final var currentHeadRotation = store.getComponent(ref, HeadRotation.getComponentType());
        if (currentTransform != null && currentHeadRotation != null) {
            to.push(new TeleportHistory.Waypoint(
                currentWorld.getName(),
                new Vector3d(currentTransform.getPosition()),
                currentHeadRotation.getRotation().clone(),
                message != null ? message : ""
            ));
        }

        final var teleportComponent = Teleport.createForPlayer(targetWorld, position, rotation);
        store.addComponent(ref, Teleport.getComponentType(), teleportComponent);
    }
}
