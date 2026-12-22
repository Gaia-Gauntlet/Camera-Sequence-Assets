package net.lordimass.assets.sequences;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import net.lordimass.assets.keyframes.GlobalKeyframe;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public abstract class CSASequenceAsset extends SequenceAsset {
    @Nonnull
    public static final BuilderCodec<@NotNull CSASequenceAsset> CODEC = BuilderCodec
        .abstractBuilder(
            CSASequenceAsset.class,
            SequenceAsset.ABSTRACT_CODEC)
        .documentation("A sequence which runs using CSA's default execution method. Currently " +
            "that just means that it *isn't* a camera sequence.")
        .build();

    public CSASequenceAsset() {
        super();
    }

    public CSASequenceAsset(String id) {
        super(id);
    }

    protected void playRecursive(SequenceContext context, @Nullable Runnable onComplete, List<SequenceKeyframe> frames) {
        if (frames.isEmpty()) {
            if (onComplete != null) onComplete.run();
            return;
        }
        var frame = frames.removeFirst();
        if (!frame.isEnabled()) {
            playRecursive(context, onComplete, frames);
            return;
        }

        if (frame.isWaitForCompletion()) {
            frame.run(context, () -> playRecursive(context, onComplete, frames));
        } else {
            frame.run(context);
            playRecursive(context, onComplete, frames);
        }
    }
}
