package net.lordimass.assets.keyframes;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class SequenceKeyframe {
    @Nonnull public static final BuilderCodec<@NotNull SequenceKeyframe> ABSTRACT_CODEC = BuilderCodec
        .abstractBuilder(SequenceKeyframe.class)
        .appendInherited(new KeyedCodec<>("Comments", Codec.STRING),
            (keyframe, comments) -> keyframe.comments = comments,
            SequenceKeyframe::getComments,
            (cameraKeyframe, parent) -> cameraKeyframe.comments = parent.comments
        )
        .add()
        .build();

    @Getter String comments;

    public SequenceKeyframe() {}

    public SequenceKeyframe(String comments) {
        this.comments = comments;
    }

    /**
     * Calculates how far through the sequence this frame should start playing.
     */
    public double getStartTimestamp(SequenceKeyframe[] keyframes) {
        double time = 0;
        for (SequenceKeyframe frame : keyframes) {
            if (frame.equals(this)) return time;
            time += frame.getDurationSeconds();
        }
        return time;
    }

    public abstract void run(SequenceContext ctx, @Nullable Runnable onCompletion);

    public void run(SequenceContext ctx) {
        run(ctx, null);
    }

    public double getDurationSeconds() {
        return 0;
    }

    public boolean isWaitForCompletion() {
        return true;
    }

    public boolean isEnabled() {
        return true;
    }
}
