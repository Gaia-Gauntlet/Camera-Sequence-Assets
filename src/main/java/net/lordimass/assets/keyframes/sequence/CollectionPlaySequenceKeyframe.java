package net.lordimass.assets.keyframes.sequence;

import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.sequences.SequenceAsset;
import org.jspecify.annotations.Nullable;

public class CollectionPlaySequenceKeyframe extends CollectionSequenceKeyframe {
//    public static final BuilderCodec<@NonNull CollectionPlaySequenceKeyframe> CODEC = BuilderCodec
//        .builder(CollectionPlaySequenceKeyframe.class, CollectionPlaySequenceKeyframe::new, GlobalAwaitedKeyframe.ABSTRACT_CODEC)
//        .appendInherited(new KeyedCodec<>("Sequence", SequenceAsset.CHILD_ASSET_CODEC),
//            (c, v) -> c.sequenceName = v,
//            c -> c.sequenceName,
//            (a, b) -> a.sequenceName = b.sequenceName)
//        .add()
//        .appendInherited(new KeyedCodec<>("Global", Codec.BOOLEAN),
//            (c, v) -> c.global = v,
//            c -> c.global,
//            (a, b) -> a.global = b.global)
//        .documentation("Whether this sequence should be played to all players in the world, irrespective of context.")
//        .add()
//        .build();

    @Getter private String sequenceName;
    @Getter private boolean global = true;

    @Override
    public void run(SequenceContext ctx, @Nullable Runnable onCompletion) {
//        var seq = getSequence();
//        if (seq == null) {
//            if (onCompletion != null) onCompletion.run();
//            return;
//        }
//        if (global) {
//            seq.play(ctx.world(), null, onCompletion);
//        } else {
//            if (ctx.targetPlayer() == null) {
//                for (PlayerRef playerRef : ctx.world().getPlayerRefs()) {
//                    seq.play(ctx.world(), playerRef, onCompletion);
//                }
//            }
//            else seq.play(ctx.world(), ctx.targetPlayer(), onCompletion);
//        }
    }

    @Override
    public double getDurationSeconds() {
        var seq = getSequence();
        if (seq == null) return 0;
        return seq.getDurationSeconds();
    }

    @Nullable
    private SequenceAsset getSequence() {
        return SequenceAsset.getAssetMap().getAsset(sequenceName);
    }
}
