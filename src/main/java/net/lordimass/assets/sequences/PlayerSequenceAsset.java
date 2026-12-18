package net.lordimass.assets.sequences;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;

public class PlayerSequenceAsset extends SequenceAsset{
    @Nonnull
    public static final BuilderCodec<@NotNull GlobalSequenceAsset> CODEC = BuilderCodec.builder(
            GlobalSequenceAsset.class,
            GlobalSequenceAsset::new,
            SequenceAsset.ABSTRACT_CODEC
        )
        .documentation("A sequence which affects only the player it is played to")
//        .appendInherited(new KeyedCodec<>("Keyframes", new ArrayCodec<>(GlobalKeyframe.CODEC, GlobalKeyframe[]::new)),
//            (asset, keyframes) -> asset.keyframes = keyframes != null ? keyframes : new SequenceKeyframe[0],
//            SequenceAsset::getKeyframes,
//            (a, b) -> a.keyframes = b.keyframes
//        )
//        .addValidator(Validators.nonNull())
//        .addValidator(Validators.nonEmptyArray())
//        .add()
        .build();

    @Getter private SequenceKeyframe[] keyframes;

    @Override
    public void play(SequenceContext ctx, @Nullable Runnable onComplete) {

    }

    @Override
    public SequenceAsset clone() {
        return null;
    }
}
