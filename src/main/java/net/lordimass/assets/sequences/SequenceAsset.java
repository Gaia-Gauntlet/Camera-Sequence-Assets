package net.lordimass.assets.sequences;

import com.hypixel.hytale.assetstore.AssetExtraInfo;
import com.hypixel.hytale.assetstore.AssetKeyValidator;
import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.codec.AssetCodecMapCodec;
import com.hypixel.hytale.assetstore.codec.ContainedAssetCodec;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.validation.ValidatorCache;
import com.hypixel.hytale.logger.HytaleLogger;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class SequenceAsset implements JsonAssetWithMap<String, DefaultAssetMap<String, SequenceAsset>> {
    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public static final String ASSET_PATH = "CameraSequence/Sequence";

    private static AssetStore<String, SequenceAsset, DefaultAssetMap<String, SequenceAsset>> assetStore;

    public static final AssetCodecMapCodec<String, SequenceAsset> CODEC = new AssetCodecMapCodec<>(
        Codec.STRING,
        (t, k) -> t.id = k, t -> t.id,
        (t, data) -> t.data = data, t -> t.data
    );

    @Nonnull
    public static final Codec<String> CHILD_ASSET_CODEC = new ContainedAssetCodec<>(SequenceAsset.class, CODEC);

    @Nonnull
    public static final Codec<String[]> CHILD_ASSET_CODEC_ARRAY = new ArrayCodec<>(CHILD_ASSET_CODEC, String[]::new);

    @Nonnull public static final BuilderCodec<@NotNull SequenceAsset> ABSTRACT_CODEC = BuilderCodec
        .abstractBuilder(SequenceAsset.class)
        .appendInherited(new KeyedCodec<>("Important", Codec.BOOLEAN),
            (c, v) -> c.important = v,
            c -> c.important,
            (a, b) -> a.important = b.important)
        .documentation("Whether this sequence is classified as 'important'. If it is not, it will" +
            " not be suggested as a sequence to play through the /sequence command (although it " +
            "can still be typed manually, it just won't be suggested).\nThis is useful when " +
            "segmenting sequences to prevent clogging up the autocomplete.")
        .add()
        .build();

    public static final ValidatorCache<String> VALIDATOR_CACHE = new ValidatorCache<>(new AssetKeyValidator<>(SequenceAsset::getAssetStore));

    AssetExtraInfo.Data data;
    @Getter String id;
    @Getter boolean important = true;

    public SequenceAsset() {}

    public SequenceAsset(@Nonnull String id) {
        this.id = id;
    }

    public static AssetStore<String, SequenceAsset, DefaultAssetMap<String, SequenceAsset>> getAssetStore() {
        if (assetStore == null) assetStore = AssetRegistry.getAssetStore(SequenceAsset.class);
        return assetStore;
    }

    public static DefaultAssetMap<String, SequenceAsset> getAssetMap() {
        return getAssetStore().getAssetMap();
    }

    public abstract SequenceKeyframe[] getKeyframes();

    public abstract void play(SequenceContext ctx, @Nullable Runnable onComplete);

//    private void onComplete(SequenceContext ctx, @Nullable Runnable onComplete) {
//        ctx.unregister();
//
//        // Clean up any spawned entities
//        Store<EntityStore> store = ctx.world().getEntityStore().getStore();
//        store.forEachEntityParallel(
//            Query.and(SequenceEphemeral.getComponentType(), SequenceEntityComponent.getComponentType()),
//            (i, chunk, commandBuffer) -> cleanUpEntity(ctx, i, chunk, commandBuffer)
//        );
//
//        if (onComplete != null) onComplete.run();
//    }
//
//    private static void cleanUpEntity(SequenceContext ctx, int i, ArchetypeChunk<EntityStore> chunk, CommandBuffer<EntityStore> commandBuffer) {
//        // Only clean up entities for this current sequence.
//        var seqEntityComp = chunk.getComponent(i, SequenceEntityComponent.getComponentType());
//        assert seqEntityComp != null;
//        if (!seqEntityComp.getSequenceId().equals(ctx.sequenceId())) return;
//
//        commandBuffer.removeEntity(chunk.getReferenceTo(i), RemoveReason.REMOVE);
//    }

    public void play(SequenceContext ctx) {
        play(ctx, null);
    }

    public double getDurationSeconds() {
        double duration = 0;
        for (SequenceKeyframe keyframe : getKeyframes()) {
            duration += keyframe.getDurationSeconds();
        }
        return duration;
    }

    public abstract SequenceAsset clone();
}
