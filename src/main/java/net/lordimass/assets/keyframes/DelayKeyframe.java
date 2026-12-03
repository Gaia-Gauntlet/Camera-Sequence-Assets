package net.lordimass.assets.keyframes;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.HytaleServer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.concurrent.TimeUnit;

public class DelayKeyframe extends GlobalAwaitedKeyframe {
    @Nonnull public static final BuilderCodec<@NotNull DelayKeyframe> CODEC = BuilderCodec
        .builder(DelayKeyframe.class, DelayKeyframe::new, GlobalAwaitedKeyframe.ABSTRACT_CODEC)
        .documentation("Wait for the given length of time before executing the next keyframe")
        .appendInherited(new KeyedCodec<>("Duration", Codec.DOUBLE),
            (c, v) -> c.durationSeconds = v,
            DelayKeyframe::getDurationSeconds,
            (a, b) -> a.durationSeconds = b.durationSeconds
        )
        .documentation("The length of this keyframe.")
        .add()
        .build();

    @Getter double durationSeconds;

    public DelayKeyframe() {
        super();
    }

    public DelayKeyframe(boolean waitForCompletion, double durationSeconds) {
        super(waitForCompletion);
        this.durationSeconds = durationSeconds;
    }

    @Override
    public void run(SequenceContext context, @Nullable Runnable onCompletion) {
        if (onCompletion == null) return;

        HytaleServer.get().getTaskRegistry().schedule(
            onCompletion,
            (long) (durationSeconds * 1000000),
            TimeUnit.MICROSECONDS,
            context.world()
        );
    }
}
