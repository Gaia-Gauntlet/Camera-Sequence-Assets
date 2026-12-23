package net.lordimass.assets.keyframes.global;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.protocol.AnimationSlot;
import com.hypixel.hytale.protocol.packets.entities.PlayAnimation;
import com.hypixel.hytale.server.core.entity.Entity;
import com.hypixel.hytale.server.core.modules.entity.component.ModelComponent;
import com.hypixel.hytale.server.core.modules.entity.tracker.NetworkId;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.components.NpcSelector;
import net.lordimass.utils.SequenceNpcUtils;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;

public class GlobalNpcAnimationKeyframe extends GlobalKeyframe {
    public static final BuilderCodec<@NotNull GlobalNpcAnimationKeyframe> CODEC = BuilderCodec
        .builder(GlobalNpcAnimationKeyframe.class, GlobalNpcAnimationKeyframe::new, GlobalKeyframe.ABSTRACT_CODEC)
        .documentation("Move an NPC that was spawned by a sequence")
        .appendInherited(new KeyedCodec<>("Selector", NpcSelector.CODEC),
            (c, v) -> c.selector = v,
            c -> c.selector,
            (a, b) -> a.selector = b.selector)
        .documentation("Selector for the NPC(s) to animate")
        .addValidator(Validators.nonNull())
        .add()
        .appendInherited(new KeyedCodec<>("EntityAnimationId", Codec.STRING),
            (c, v) -> c.animationId = v,
            c -> c.animationId,
            (a, b) -> a.animationId = b.animationId)
        .add()
        .appendInherited(new KeyedCodec<>("AnimationSlot", new EnumCodec<>(AnimationSlot.class)),
            (c, v) -> c.animationSlot = v,
            c -> c.animationSlot,
            (a, b) -> a.animationSlot = b.animationSlot)
        .add()
        .build();

    @Getter private NpcSelector selector;
    @Getter private AnimationSlot animationSlot = AnimationSlot.Status;
    @Getter private String animationId;

    @Override
    public void runInternal(SequenceContext ctx) {
        var store = ctx.world().getEntityStore().getStore();
        SequenceNpcUtils.applyToAllMatching(
            store, selector,
            (i, chunk, buffer) -> playAnimation(ctx, i, chunk, buffer),
            ModelComponent.getComponentType()
        );
    }

    private void playAnimation(
        SequenceContext ctx,
        int i,
        ArchetypeChunk<EntityStore> chunk,
        CommandBuffer<EntityStore> buffer
    ) {
        var modelComponent = chunk.getComponent(i, ModelComponent.getComponentType());
        assert modelComponent != null;
        var model = modelComponent.getModel();

        if (animationSlot != AnimationSlot.Action && animationSlot != AnimationSlot.Emote && animationId != null && model != null && !model.getAnimationSetMap().containsKey(animationId)) {
            Entity.LOGGER.atWarning().atMostEvery(1, TimeUnit.MINUTES).log("Missing animation '%s' for Model '%s'", animationId, model.getModelAssetId());
            return;
        }

        // Send the animation packet to all players. Culling based on distance sometimes causes
        // issues, so I've chosen to forgo the performance boost that culling gives for the sake of
        // consistency on a keyframe type which is already tricky to get working right.

        // TECHNICALLY, this should only be a player keyframe since it's possible to play it to a
        // single player, but that would likely just be confusing from a user perspective

        final var networkIdComponent = chunk.getComponent(i, NetworkId.getComponentType());
        assert networkIdComponent != null;
        final var animationPacket = new PlayAnimation(networkIdComponent.getId(), null, animationId, animationSlot);

        for (PlayerRef playerRef : ctx.world().getPlayerRefs()) {
            playerRef.getPacketHandler().writeNoCache(animationPacket);
        }
    }
}
