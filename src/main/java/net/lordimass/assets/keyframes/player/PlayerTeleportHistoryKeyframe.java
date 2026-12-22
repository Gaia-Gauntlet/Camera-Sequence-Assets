package net.lordimass.assets.keyframes.player;

import com.hypixel.hytale.builtin.teleport.components.TeleportHistory;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.console.ConsoleSender;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import lombok.Getter;
import net.lordimass.assets.keyframes.GlobalKeyframe;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.utils.TeleportUtils;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;
import java.lang.reflect.Field;
import java.util.Deque;
import java.util.HashSet;

import static com.hypixel.hytale.server.core.Message.translation;

public class PlayerTeleportHistoryKeyframe extends PlayerSequenceKeyframe {

    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public static final BuilderCodec<@NotNull PlayerTeleportHistoryKeyframe> CODEC = BuilderCodec
        .builder(PlayerTeleportHistoryKeyframe.class, PlayerTeleportHistoryKeyframe::new, PlayerSequenceKeyframe.ABSTRACT_CODEC)
        .documentation("Teleport the player back (or forwards) in their Teleport history")
        .appendInherited(new KeyedCodec<>("Forwards", Codec.INTEGER),
            (c, v) -> c.forwards = v,
            c -> c.forwards,
            (a, b) -> a.forwards = b.forwards)
        .add()
        .appendInherited(new KeyedCodec<>("Backwards", Codec.INTEGER),
            (c, v) -> c.backwards = v,
            c -> c.backwards,
            (a, b) -> a.backwards = b.backwards)
        .add()
        .build();

    @Getter private int forwards;
    @Getter private int backwards;

    @Override
    public void runInternal(SequenceContext ctx) {
        var targetPlayer = withTargetPlayer(ctx);
        var ref = targetPlayer.getReference();
        if (ref == null || !ref.isValid()) return;
        var store = ref.getStore();

        final var history = store.ensureAndGetComponent(ref, TeleportHistory.getComponentType());
        var count = forwards - backwards;

        Deque<TeleportHistory.Waypoint> forwardQueue;
        Deque<TeleportHistory.Waypoint> backQueue;
        try {
            var forwardField = TeleportHistory.class.getDeclaredField("forward");
            var backField = TeleportHistory.class.getDeclaredField("back");
            forwardField.setAccessible(true);
            backField.setAccessible(true);
            forwardQueue = (Deque<TeleportHistory.Waypoint>) forwardField.get(history);
            backQueue = (Deque<TeleportHistory.Waypoint>) backField.get(history);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            LOGGER.atSevere().withCause(e).log("Failed to access history forward or back fields.");
            return;
        }

        // FORWARD
        if (count > 0) TeleportUtils.go(store, ref, forwardQueue, backQueue, count, true);
        // BACKWARD
        else TeleportUtils.go(store, ref, backQueue, forwardQueue, -1*count, false);
    }
}
