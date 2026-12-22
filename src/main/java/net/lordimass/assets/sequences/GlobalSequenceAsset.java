package net.lordimass.assets.sequences;

import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.validation.Validators;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.lordimass.assets.keyframes.GlobalKeyframe;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GlobalSequenceAsset extends CSASequenceAsset {

    @Nonnull public static final BuilderCodec<@NotNull GlobalSequenceAsset> CODEC = BuilderCodec.builder(
            GlobalSequenceAsset.class,
            GlobalSequenceAsset::new,
            CSASequenceAsset.ABSTRACT_CODEC
        )
        .documentation("A sequence which affects the entire world.")
        .appendInherited(new KeyedCodec<>("Keyframes", new ArrayCodec<>(GlobalKeyframe.CODEC, GlobalKeyframe[]::new)),
            (asset, keyframes) -> asset.keyframes = keyframes,
            asset -> asset.keyframes,
            (a, b) -> a.keyframes = b.keyframes
        )
        .addValidator(Validators.nonNull())
        .add()
        .build();

    @Getter GlobalKeyframe[] keyframes;

    public GlobalSequenceAsset() {
        super();
    }

    public GlobalSequenceAsset(String id, GlobalKeyframe[] keyframes) {
        super(id);
        this.keyframes = keyframes;
    }

    public void play(@Nonnull SequenceContext context, @Nullable Runnable onComplete) {
        List<SequenceKeyframe> frames = new ArrayList<>(Arrays.asList(keyframes));
        playRecursive(context, onComplete, frames);
    }

    @Override
    public SequenceAsset clone() {
        return new GlobalSequenceAsset(id, keyframes);
    }
}
