package net.lordimass.assets.keyframes.camera;

import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Vector3dUtil;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

public class CameraLookingAtKeyframe extends CameraKeyframe {
    public static final BuilderCodec<@NotNull CameraLookingAtKeyframe> CODEC = BuilderCodec
        .builder(CameraLookingAtKeyframe.class, CameraLookingAtKeyframe::new, CameraKeyframe.ABSTRACT_CODEC)
        .append(new KeyedCodec<>("LookAtPoint", Vector3dUtil.CODEC),
            (keyframe, lookAtPoint) -> keyframe.lookAtPoint = lookAtPoint,
            CameraLookingAtKeyframe::getLookAtPoint
        )
        .addValidator(Validators.nonNull())
        .add()
        .build();

    @Getter
    private Vector3d lookAtPoint;

    protected CameraLookingAtKeyframe() {
    }
}
