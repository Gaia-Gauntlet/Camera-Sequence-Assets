package net.lordimass.assets.keyframes;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.codec.schema.SchemaContext;
import com.hypixel.hytale.codec.schema.config.Schema;
import com.hypixel.hytale.codec.validation.ValidationResults;
import com.hypixel.hytale.codec.validation.Validator;
import com.hypixel.hytale.math.Axis;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.math.vector.Vector3dUtil;
import com.hypixel.hytale.server.core.console.ConsoleSender;
import com.hypixel.hytale.server.core.prefab.PrefabStore;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;

public class GlobalPrefabKeyframe extends GlobalKeyframe{
    @Nonnull
    public static final BuilderCodec<@NotNull GlobalPrefabKeyframe> CODEC = BuilderCodec
        .builder(GlobalPrefabKeyframe.class, GlobalPrefabKeyframe::new, GlobalKeyframe.ABSTRACT_CODEC)
        .documentation("Place a prefab in the world.")
        .appendInherited(new KeyedCodec<>("Prefab", Codec.STRING),
            (c, v) -> c.prefab = v + ".prefab.json",
            c -> c.prefab != null ? c.prefab.replace(".prefab.json", "") : null,
            (a, b) -> a.prefab = b.prefab
        )
        .addValidator(PrefabValidator.INSTANCE)
        .documentation("The path to the prefab to place, relative to the Prefabs server asset directory.")
        .add()
        .appendInherited(new KeyedCodec<>("Transform", Transform.CODEC),
            (c, v) -> c.transform = v,
            c -> c.transform,
            (a, b) -> a.transform = b.transform)
        .add()
        .appendInherited(new KeyedCodec<>("Flip", new EnumCodec<>(Axis.class)),
            (c, v) -> c.flip = v,
            c -> c.flip,
            (a, b) -> a.flip = b.flip)
        .add()
        .build();

    @Getter private String prefab;
    @Getter private Transform transform = new Transform();
    @Getter @Nullable private Axis flip = null;

    @Override
    public void run(SequenceContext ctx, @Nullable Runnable onCompletion) {
        var path = PrefabStore.get().findAssetPrefabPath(prefab);
        if (path == null) { // Validator didn't do a very good job if this happens :P
            if (onCompletion != null) onCompletion.run();
            return;
        }
        var selection = PrefabStore.get().getPrefab(path);
        var rotation = transform.getRotation();
        selection = selection.rotateArbitrary(rotation.yaw(), rotation.pitch(), rotation.roll());
        if (flip != null) selection = selection.flip(flip);

        selection.place(
            ConsoleSender.INSTANCE,
            ctx.world(),
            Vector3dUtil.toVector3i(transform.getPosition()),
            null
        );

        if (onCompletion != null) onCompletion.run();
    }

    public static class PrefabValidator implements Validator<String> {
        public static final PrefabValidator INSTANCE = new PrefabValidator();

        @Override
        public void accept(String prefab, ValidationResults validationResults) {
            var prefabs = PrefabStore.get();

            var path = prefabs.findAssetPrefabPath(prefab + ".prefab.json");
            if (path == null) {
                validationResults
                    .fail("No prefab found with name: " + prefab);
                return;
            }
            var exists = prefabs.prefabExists(path);
            if (!exists) validationResults
                .fail("Prefab not found at detected path " + path);
        }

        @Override
        public void updateSchema(SchemaContext schemaContext, Schema schema) {}
    }
}
