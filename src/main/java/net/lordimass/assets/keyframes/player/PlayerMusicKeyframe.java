package net.lordimass.assets.keyframes.player;

import com.hypixel.hytale.builtin.audio.components.ForcedMusicTracker;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.asset.type.musiccontainer.config.MusicContainer;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;

public class PlayerMusicKeyframe extends PlayerSequenceKeyframe {
    @Nonnull
    public static final BuilderCodec<@NotNull PlayerMusicKeyframe> CODEC = BuilderCodec
        .builder(PlayerMusicKeyframe.class, PlayerMusicKeyframe::new, PlayerSequenceKeyframe.ABSTRACT_CODEC)
        .documentation("Force play a music track.")
        .appendInherited(new KeyedCodec<>("MusicContainer", MusicContainer.CHILD_ASSET_CODEC),
            (c, v) -> c.music = v,
            c -> c.music,
            (a, b) -> a.music = b.music
        )
        .addValidatorLate(MusicContainer.VALIDATOR_CACHE.getValidator()::late)
        .documentation("The music container to play.")
        .add()
        .build();

    @Getter @Nullable private String music;

    @Override
    public void runInternal(SequenceContext ctx) {
        var index = music != null
            ? MusicContainer.getAssetMap().getIndex(music)
            : MusicContainer.EMPTY_ID;

        var target = withTargetPlayer(ctx);
        var ref = target.getReference();
        if (ref == null || !ref.isValid()) return;
        var store = ref.getStore();
        var forcedMusic = store.ensureAndGetComponent(ref, ForcedMusicTracker.getComponentType());
        forcedMusic.setCurrentContainerIndex(index);
    }
}
