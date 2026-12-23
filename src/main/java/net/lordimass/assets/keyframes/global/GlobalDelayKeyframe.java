package net.lordimass.assets.keyframes.global;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.HytaleServer;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.concurrent.TimeUnit;

public class GlobalDelayKeyframe extends GlobalKeyframe {
    @Nonnull public static final BuilderCodec<@NotNull GlobalDelayKeyframe> CODEC = BuilderCodec
        .builder(GlobalDelayKeyframe.class, GlobalDelayKeyframe::new, GlobalKeyframe.ABSTRACT_CODEC)
        .documentation("Wait for the given length of time before executing the next keyframe")
        .appendInherited(new KeyedCodec<>("Duration", Codec.DOUBLE),
            (c, v) -> c.durationSeconds = v,
            c -> c.durationSeconds,
            (a, b) -> a.durationSeconds = b.durationSeconds
        )
        .documentation("The length of this keyframe.")
        .add()
        .appendInherited(new KeyedCodec<>("WaitForCompletion", Codec.BOOLEAN),
            (c, v) -> c.waitForCompletion = v,
            c -> c.waitForCompletion,
            (a, b) -> a.waitForCompletion = b.waitForCompletion)
        .documentation("Whether the sequence should wait for this to complete before starting the next keyframe.")
        .add()
        .build();

    @Getter double durationSeconds;
    @Getter boolean waitForCompletion;

    @Override
    public void run(SequenceContext ctx, @Nullable Runnable onCompletion) {
        if (onCompletion == null) return;

        HytaleServer.get().getTaskRegistry().schedule(
            onCompletion,
            (long) (durationSeconds * 1000000),
            TimeUnit.MICROSECONDS,
            ctx.world()
        );
    }

    /** Should be overridden by any class that inherits from this. */
    @Override
    public void runInternal(SequenceContext ctx) {}
}
