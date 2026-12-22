package net.lordimass.assets.keyframes.player;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.protocol.Color;
import com.hypixel.hytale.server.core.asset.type.particle.config.ParticleSystem;
import com.hypixel.hytale.server.core.codec.ProtocolCodecs;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import lombok.Getter;
import net.lordimass.assets.keyframes.GlobalKeyframe;
import net.lordimass.assets.keyframes.SequenceContext;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class PlayerSpawnParticleKeyframe extends PlayerSequenceKeyframe {

    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public static final BuilderCodec<@NotNull PlayerSpawnParticleKeyframe> CODEC = BuilderCodec
        .builder(PlayerSpawnParticleKeyframe.class, PlayerSpawnParticleKeyframe::new, PlayerSequenceKeyframe.ABSTRACT_CODEC)
        .documentation("Spawn a particle effect")
        .appendInherited(new KeyedCodec<>("ParticleName", Codec.STRING),
            (c, v) -> c.particleName = v,
            c -> c.particleName,
            (a, b) -> a.particleName = b.particleName)
        .addValidatorLate(ParticleSystem.VALIDATOR_CACHE.getValidator()::late)
        .add()
        .appendInherited(new KeyedCodec<>("TargetTransform", Transform.CODEC_DEGREES),
            (c, v) -> c.targetTransform = v,
            c -> c.targetTransform,
            (a, b) -> a.targetTransform = b.targetTransform)
        .add()
        .appendInherited(new KeyedCodec<>("Scale", Codec.FLOAT),
            (c, v) -> c.scale = v,
            c -> c.scale,
            (a, b) -> a.scale = b.scale)
        .add()
        .documentation("The scale of the particle")
        .appendInherited(new KeyedCodec<>("Color", ProtocolCodecs.COLOR),
            (c, v) -> c.color = v,
            c -> c.color,
            (a, b) -> a.color = b.color)
        .add()
        .documentation("The color of the particle.")
        .appendInherited(new KeyedCodec<>("MaxDuration", Codec.FLOAT),
            (c, v) -> c.maxDuration = v,
            c -> c.maxDuration,
            (a, b) -> a.maxDuration = b.maxDuration)
        .add()
        .appendInherited(new KeyedCodec<>("RelativeToPlayer", Codec.BOOLEAN),
            (c, v) -> c.relativeToPlayer = v,
            c -> c.relativeToPlayer,
            (a, b) -> a.relativeToPlayer = b.relativeToPlayer)
        .documentation("Whether the particle spawn transform should be relative to the player's transform.")
        .add()
        .build();

    @Getter private String particleName;
    @Getter private Transform targetTransform = new Transform(new Vector3d(), new Rotation3f(0,0,0));
    @Getter private float scale = 1;
    @Nullable @Getter private Color color;
    @Getter float maxDuration;
    @Getter private boolean relativeToPlayer;

    @Override
    public void runInternal(SequenceContext ctx) {
        var ref = withTargetPlayer(ctx).getReference();
        if (ref == null || !ref.isValid()) return;
        var store = ref.getStore();

        Transform spawnLocation = targetTransform.clone();
        if (relativeToPlayer) {
            var playerTransformComp = store.getComponent(ref, TransformComponent.getComponentType());
            var playerHeadRotation = store.getComponent(ref, HeadRotation.getComponentType());
            if (playerTransformComp == null || playerHeadRotation == null) return;
            spawnLocation.getPosition().add(playerTransformComp.getPosition());
            spawnLocation.getRotation().add(playerHeadRotation.getRotation());
        }

        var pos = spawnLocation.getPosition();
        var rot = spawnLocation.getRotation();

        ParticleUtil.spawnParticleEffect(
            particleName,
            pos.x, pos.y, pos.z,
            rot.x, rot.y, rot.z,
            scale,
            color,
            null,
            List.of(ref),
            store,
            maxDuration
        );

    }
}
