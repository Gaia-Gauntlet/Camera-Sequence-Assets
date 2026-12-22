package net.lordimass.assets.keyframes.player;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.lookup.CodecMapCodec;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;

import javax.annotation.Nullable;

public abstract class PlayerSequenceKeyframe extends SequenceKeyframe {
    public static CodecMapCodec<PlayerSequenceKeyframe> CODEC = new CodecMapCodec<>();

    public static BuilderCodec<PlayerSequenceKeyframe> ABSTRACT_CODEC = BuilderCodec
        .abstractBuilder(PlayerSequenceKeyframe.class, SequenceKeyframe.ABSTRACT_CODEC)
        .documentation("A keyframe which can be played by a player sequence.")
        .build();

    public void run(SequenceContext ctx, @Nullable Runnable onCompletion) {
        runInternal(ctx);
        if (onCompletion != null) onCompletion.run();
    }

    public abstract void runInternal(SequenceContext ctx);

    PlayerRef withTargetPlayer(SequenceContext ctx) {
        if (ctx.targetPlayer() == null) {
            throw new IllegalArgumentException("targetPlayer cannot be null for a Player sequence!");
        }
        return ctx.targetPlayer();
    }
}
