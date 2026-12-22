package net.lordimass.assets.keyframes.player;

import com.hypixel.hytale.assetstore.codec.ContainedAssetCodec;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.math.vector.Vector3dUtil;
import com.hypixel.hytale.protocol.Position;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.protocol.packets.world.PlaySoundEvent3D;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.utils.TransformUtils;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;

public class PlayerSoundEventKeyframe extends PlayerSequenceKeyframe {
    @Nonnull
    public static final BuilderCodec<@NotNull PlayerSoundEventKeyframe> CODEC = BuilderCodec
        .builder(PlayerSoundEventKeyframe.class, PlayerSoundEventKeyframe::new, PlayerSequenceKeyframe.ABSTRACT_CODEC)
        .documentation("Play a sound event to the target player only.")
        .appendInherited(new KeyedCodec<>("SoundEvent", new ContainedAssetCodec<>(SoundEvent.class, SoundEvent.CODEC)),
            (c, v) -> c.soundEventKey = v,
            c -> c.soundEventKey,
            (a, b) -> a.soundEventKey = b.soundEventKey)
        .addValidatorLate(SoundEvent.VALIDATOR_CACHE.getValidator()::late)
        .documentation("The sound event to play.")
        .add()
        .appendInherited(new KeyedCodec<>("SoundCategory", new EnumCodec<>(SoundCategory.class)),
            (c, v) -> c.soundCategory = v,
            c -> c.soundCategory,
            (a, b) -> a.soundCategory = b.soundCategory
        )
        .documentation("Sound category to play this effect in.")
        .add()
        .appendInherited(new KeyedCodec<>("Position", Vector3dUtil.CODEC),
            (c, v) -> c.position = v,
            c -> c.position,
            (a, b) -> a.position = b.position)
        .documentation("The position to play the sound from. If not provided, the sound will be " +
            "played to the player directly.")
        .add()
        .appendInherited(new KeyedCodec<>("VolumeModifier", Codec.FLOAT),
            (c, v) -> c.volumeModifier = v,
            c -> c.volumeModifier,
            (a, b) -> a.volumeModifier = b.volumeModifier)
        .documentation("Volume modifier (linear gain)")
        .add()
        .appendInherited(new KeyedCodec<>("PitchModifier", Codec.FLOAT),
            (c, v) -> c.pitchModifier = v,
            c -> c.pitchModifier,
            (a, b) -> a.pitchModifier = b.pitchModifier)
        .documentation("Pitch modifier (linear pitch)")
        .add()
        .appendInherited(new KeyedCodec<>("RelativeToPlayer", Codec.BOOLEAN),
            (c, v) -> c.relativeToPlayer = v,
            c -> c.relativeToPlayer,
            (a, b) -> a.relativeToPlayer = b.relativeToPlayer)
        .documentation("Whether the sound position should be relative to the player position. " +
            "Only takes effect if 'Position' is set.")
        .add()
        .build();

    @Getter private String soundEventKey;
    @Getter private SoundCategory soundCategory = SoundCategory.SFX;
    @Getter @Nullable private Vector3d position;
    @Getter private float volumeModifier = 1f;
    @Getter private float pitchModifier = 1f;
    @Getter private boolean relativeToPlayer;

    @Override
    public void runInternal(SequenceContext ctx) {
        var soundEvent = SoundEvent.getAssetMap().getAsset(soundEventKey);
        if (soundEvent == null) return;
        var soundEventIndex = SoundEvent.getAssetMap().getIndex(soundEventKey);
        playSound(withTargetPlayer(ctx), soundEventIndex);
    }

    void playSound(PlayerRef playerRef, int soundEventIndex) {
        var ref = playerRef.getReference();
        if (position != null && ref != null && ref.isValid()) {
            // Playing positional sound. Ignore max distance due to known bugs and send packet
            // directly to the player.
            var calculatedPosition = relativeToPlayer
                ? TransformUtils.getPositionRelativeToPlayer(position, playerRef)
                : position;
            playerRef.getPacketHandler().write(new PlaySoundEvent3D(
                soundEventIndex,
                soundCategory,
                null,
                new Position(calculatedPosition.x, calculatedPosition.y, calculatedPosition.z),
                volumeModifier,
                pitchModifier
            ));
            return;
        }
        SoundUtil.playLocalPlayerSoundEvent(
            playerRef,
            soundEventIndex,
            soundEventIndex,
            soundCategory,
            volumeModifier,
            pitchModifier
        );
    }
}
