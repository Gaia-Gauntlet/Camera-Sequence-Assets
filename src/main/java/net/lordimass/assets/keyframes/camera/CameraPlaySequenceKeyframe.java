package net.lordimass.assets.keyframes.camera;

import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import lombok.Getter;
import net.lordimass.assets.sequences.CameraSequenceAsset;
import org.jetbrains.annotations.NotNull;

public class CameraPlaySequenceKeyframe extends CameraKeyframe {
    public static final BuilderCodec<@NotNull CameraPlaySequenceKeyframe> CODEC = BuilderCodec
        .builder(CameraPlaySequenceKeyframe.class, CameraPlaySequenceKeyframe::new, CameraKeyframe.ABSTRACT_CODEC)
        .appendInherited(new KeyedCodec<>("Sequence", CameraSequenceAsset.CHILD_ASSET_CODEC),
            (c, v) -> c.sequenceId = v,
            c -> c.sequenceId,
            (a, b) -> a.sequenceId = b.sequenceId
        )
        .addValidator(Validators.nonNull())
        .addValidator(CameraSequenceAsset.VALIDATOR)
        .add()
        .build();

    @Getter private String sequenceId;

    protected CameraPlaySequenceKeyframe() {}
}
