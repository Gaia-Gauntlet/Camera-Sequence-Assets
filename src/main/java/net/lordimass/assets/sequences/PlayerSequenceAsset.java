package net.lordimass.assets.sequences;

import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.validation.Validators;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;
import net.lordimass.assets.keyframes.player.PlayerSequenceKeyframe;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PlayerSequenceAsset extends CSASequenceAsset {
    @Nonnull
    public static final BuilderCodec<@NotNull PlayerSequenceAsset> CODEC = BuilderCodec.builder(
            PlayerSequenceAsset.class,
            PlayerSequenceAsset::new,
            CSASequenceAsset.ABSTRACT_CODEC
        )
        .documentation("A sequence which affects only the player it is played to")
        .appendInherited(new KeyedCodec<>("Keyframes", new ArrayCodec<>(PlayerSequenceKeyframe.CODEC, PlayerSequenceKeyframe[]::new)),
            (asset, keyframes) -> asset.keyframes = keyframes,
            asset -> asset.keyframes,
            (a, b) -> a.keyframes = b.keyframes
        )
        .addValidator(Validators.nonNull())
        .add()
        .build();

    @Getter private PlayerSequenceKeyframe[] keyframes;

    @Override
    public void play(SequenceContext ctx, @Nullable Runnable onComplete) {
        List<SequenceKeyframe> frames = new ArrayList<>(Arrays.asList(keyframes));
        playRecursive(ctx, onComplete, frames);
    }

    @Override
    public SequenceAsset clone() {
        return null;
    }
}
