package net.lordimass.assets.keyframes.global;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.protocol.EasingType;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.components.NpcSelector;
import net.lordimass.components.TransformingComponent;
import net.lordimass.utils.SequenceNpcUtils;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

import static net.lordimass.utils.TransformUtils.EASING_CODEC;

public class GlobalTransformNpcKeyframe extends GlobalDelayKeyframe {
    public static final BuilderCodec<@NotNull GlobalTransformNpcKeyframe> CODEC = BuilderCodec
        .builder(GlobalTransformNpcKeyframe.class, GlobalTransformNpcKeyframe::new, GlobalDelayKeyframe.CODEC)
        .documentation("Move an NPC that was spawned by a sequence")
        .appendInherited(new KeyedCodec<>("Selector", NpcSelector.CODEC),
            (c, v) -> c.selector = v,
            c -> c.selector,
            (a, b) -> a.selector = b.selector)
        .documentation("Selector for the NPC(s) to move")
        .addValidator(Validators.nonNull())
        .add()
        .appendInherited(new KeyedCodec<>("TargetTransform", Transform.CODEC_DEGREES),
            (c, v) -> c.targetTransform = v,
            c -> c.targetTransform,
            (a, b) -> a.targetTransform = b.targetTransform)
        .add()
        .appendInherited(new KeyedCodec<>("RelativeToNpc", Codec.BOOLEAN),
            (c, v) -> c.relativeToNpc = v,
            c -> c.relativeToNpc,
            (a, b) -> a.relativeToNpc = b.relativeToNpc)
        .documentation("Whether the movement should be relative to the current position/rotation " +
            "of the NPC, or global.")
        .add()
        .appendInherited(new KeyedCodec<>("Easing", EASING_CODEC),
            (c, v) -> c.easing = v == null ? EasingType.Linear : v,
            GlobalTransformNpcKeyframe::getEasing,
            (a, b) -> a.easing = b.easing)
        .documentation("The type of easing that should be used for the movement.")
        .add()
        .appendInherited(new KeyedCodec<>("RespectPreviousTransformation", Codec.BOOLEAN),
            (c, v) -> c.respectPreviousTransformation = v,
            c -> c.respectPreviousTransformation,
            (a, b) -> a.respectPreviousTransformation = b.respectPreviousTransformation)
        .documentation("When enabled, this transformation will start from the end point of any" +
            "transformation that is already in progress. This leads to more predictable and" +
            "precise positioning, but would prevent you from interrupting the transformation" +
            "at arbitrary points. In every other case, you almost certainly want this enabled.")
        .add()
        .build();

    @Getter private NpcSelector selector;
    @Getter private Transform targetTransform = new Transform(new Vector3d(), new Rotation3f(0,0,0));
    @Getter private boolean relativeToNpc;
    @Getter private EasingType easing = EasingType.Linear;
    @Getter private boolean respectPreviousTransformation = true;

    @Override
    public void runInternal(SequenceContext ctx) {
        var store = ctx.world().getEntityStore().getStore();
        SequenceNpcUtils.applyToAllMatching(
            store, selector,
            this::startTransformation,
            TransformComponent.getComponentType()
        );
    }

    private void startTransformation(
        int i,
        ArchetypeChunk<EntityStore> chunk,
        CommandBuffer<EntityStore> buffer
    ) {
        long start = System.nanoTime();
        long end = start + ((long) getDurationSeconds()) * 1000000000L;

        // If it's already transforming, use the end point as the start point of this animation to
        // ensure precision.
        var transformingComp = chunk.getComponent(i, TransformingComponent.getComponentType());
        Transform startTransform;
        if (transformingComp != null && respectPreviousTransformation) {
            startTransform = transformingComp.getEndTransform().clone();
        }
        // Otherwise, just use its current location.
        else {
            var transformComp = chunk.getComponent(i, TransformComponent.getComponentType());
            assert transformComp != null;
            startTransform = transformComp.getTransform().clone();
        }

        var endTransform = targetTransform.clone();
        if (relativeToNpc) {
            endTransform.getPosition().add(new Vector3d(startTransform.getPosition()));
            endTransform.getRotation().add(new Rotation3f(startTransform.getRotation()));
        }

        Ref<EntityStore> ref = chunk.getReferenceTo(i);
        if (chunk.getComponent(i, TransformingComponent.getComponentType()) != null) {
            buffer.removeComponent(ref, TransformingComponent.getComponentType());
        }

        buffer.replaceComponent(
            ref, TransformingComponent.getComponentType(),
            new TransformingComponent(
                start, end,
                easing,
                startTransform, endTransform,
                null
            )
        );
    }
}
