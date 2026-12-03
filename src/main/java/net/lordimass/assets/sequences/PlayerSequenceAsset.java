package net.lordimass.assets.sequences;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class PlayerSequenceAsset extends SequenceAsset {

    public static final BuilderCodec<PlayerSequenceAsset> CODEC = BuilderCodec.abstractBuilder(
            PlayerSequenceAsset.class, SequenceAsset.ABSTRACT_CODEC)
        .build();

    public PlayerSequenceAsset() {
        super();
    }

    public PlayerSequenceAsset(String id, SequenceKeyframe initialKeyframe) {
        super(id, initialKeyframe);
    }

    public PlayerSequenceAsset(String id, SequenceKeyframe[] keyframes) {
        super(id, keyframes);
    }

    abstract void play(@Nonnull SequenceContext ctx, @Nonnull PlayerRef playerRef, @Nullable Runnable onComplete);

    public void play(@Nonnull SequenceContext ctx, @Nonnull World world, @Nullable Runnable onComplete) {
        var players = new java.util.ArrayList<>(world.getPlayerRefs());
        if (players.isEmpty()) return;
        // Only give the onComplete to the first one, to prevent triggering the onComplete multiple times.
        play(ctx, players.removeFirst(), onComplete);
        for (PlayerRef playerRef : players) {
            play(ctx, playerRef, null);
        }
    }
}
