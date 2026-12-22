package net.lordimass.assets.keyframes;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.lookup.CodecMapCodec;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class SequenceKeyframe {
    @Nonnull public static final BuilderCodec<@NotNull SequenceKeyframe> ABSTRACT_CODEC = BuilderCodec
        .abstractBuilder(SequenceKeyframe.class)
        .appendInherited(new KeyedCodec<>("Title", Codec.STRING),
            (keyframe, title) -> keyframe.title = title,
            SequenceKeyframe::getTitle,
            (cameraKeyframe, parent) -> cameraKeyframe.title = parent.title
        )
        .add()
        .appendInherited(new KeyedCodec<>("Notes", Codec.STRING),
            (keyframe, notes) -> keyframe.notes = notes,
            SequenceKeyframe::getNotes,
            (cameraKeyframe, parent) -> cameraKeyframe.notes = parent.notes
        )
        .add()
        .build();

    @Getter String title;
    @Getter String notes;

    public SequenceKeyframe() {}

    public SequenceKeyframe(String title, String notes) {
        this.title = title;
        this.notes = notes;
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
}
