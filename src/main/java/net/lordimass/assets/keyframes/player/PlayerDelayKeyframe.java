package net.lordimass.assets.keyframes.player;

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

public class PlayerDelayKeyframe extends PlayerSequenceKeyframe {
    @Nonnull
    public static final BuilderCodec<@NotNull PlayerDelayKeyframe> CODEC = BuilderCodec
        .builder(PlayerDelayKeyframe.class, PlayerDelayKeyframe::new, PlayerSequenceKeyframe.ABSTRACT_CODEC)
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
            PlayerDelayKeyframe::isWaitForCompletion,
            (a, b) -> a.waitForCompletion = b.waitForCompletion
        )
        .documentation("Whether the sequence should wait for this to complete before starting the next keyframe.")
        .add()
        .build();

    private double durationSeconds;
    @Getter private boolean waitForCompletion = true;

    @Override
    public void run(SequenceContext ctx, @Nullable Runnable onCompletion) {
        runInternal(ctx);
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

    @Override
    public double getDurationSeconds() {
        return waitForCompletion ? durationSeconds : 0;
    }
}
