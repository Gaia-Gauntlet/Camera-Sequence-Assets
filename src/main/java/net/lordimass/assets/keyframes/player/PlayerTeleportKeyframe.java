package net.lordimass.assets.keyframes.player;

import com.hypixel.hytale.builtin.teleport.components.TeleportHistory;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import lombok.Getter;
import net.lordimass.assets.keyframes.GlobalKeyframe;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.utils.TransformUtils;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;

public class PlayerTeleportKeyframe extends PlayerSequenceKeyframe {

    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public static final BuilderCodec<@NotNull PlayerTeleportKeyframe> CODEC = BuilderCodec
        .builder(PlayerTeleportKeyframe.class, PlayerTeleportKeyframe::new, PlayerSequenceKeyframe.ABSTRACT_CODEC)
        .documentation("Teleport the player to a new location")
        .appendInherited(new KeyedCodec<>("TargetTransform", Transform.CODEC_DEGREES),
            (c, v) -> c.targetTransform = v,
            c -> c.targetTransform,
            (a, b) -> a.targetTransform = b.targetTransform)
        .add()
        .appendInherited(new KeyedCodec<>("HeadRotation", Rotation3f.PARTIAL_TELEPORT_CODEC),
            (c, v) -> c.headRotation = v,
            c -> c.headRotation,
            (a, b) -> a.headRotation = b.headRotation)
        .add()
        .appendInherited(new KeyedCodec<>("RelativeToPlayer", Codec.BOOLEAN),
            (c, v) -> c.relativeToPlayer = v,
            c -> c.relativeToPlayer,
            (a, b) -> a.relativeToPlayer = b.relativeToPlayer)
        .documentation("Whether the movement should be relative to the current position/rotation " +
            "of the player, or global.")
        .add()
        .build();

    @Getter private Transform targetTransform = new Transform(new Vector3d(), new Rotation3f(0,0,0));
    @Getter @Nullable private Rotation3f headRotation;
    @Getter private boolean relativeToPlayer;

    @Override
    public void runInternal(SequenceContext ctx) {
        var world = ctx.world();

        var targetPlayer = withTargetPlayer(ctx);
        var calculatedTransform = targetTransform.clone();
        if (relativeToPlayer) {
            calculatedTransform = TransformUtils.getTransformRelativeToPlayer(calculatedTransform, targetPlayer);
        }

        var ref = targetPlayer.getReference();
        if (ref == null || !ref.isValid()) return;
        var store = ref.getStore();

        var teleport = Teleport.createForPlayer(world, calculatedTransform);
        if (headRotation != null) {
            if (relativeToPlayer) {
                var eyeTransform = TransformUtils.getEyeTransform(ref, store);
                eyeTransform.setRotation(eyeTransform.getRotation().add(headRotation));
                teleport.setHeadRotation(eyeTransform.getRotation());
            } else {
                teleport.setHeadRotation(headRotation);
            }
        }

        var playerTransformComp = store.ensureAndGetComponent(ref, TransformComponent.getComponentType());
        final var history = store.ensureAndGetComponent(ref, TeleportHistory.getComponentType());
        history.append(world,
            new Vector3d(playerTransformComp.getPosition()),
            new Rotation3f(playerTransformComp.getRotation()),
            "Teleport Keyframe"
        );

        store.addComponent(ref, Teleport.getComponentType(), teleport);
    }
}
