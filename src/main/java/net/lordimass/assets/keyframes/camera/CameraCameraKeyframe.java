package net.lordimass.assets.keyframes.camera;

import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.protocol.EasingType;
import lombok.Getter;
import net.lordimass.assets.DepthOfFieldSettingsAsset;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class CameraCameraKeyframe extends CameraKeyframe {
    public static final BuilderCodec<@NotNull CameraCameraKeyframe> CODEC = BuilderCodec
        .builder(CameraCameraKeyframe.class, CameraCameraKeyframe::new, CameraKeyframe.ABSTRACT_CODEC)
        .append(new KeyedCodec<>("Look", Rotation3f.CODEC),
            (keyframe, look) -> keyframe.look = look,
            CameraCameraKeyframe::getLook
        )
        .addValidator(Validators.nonNull())
        .add()
        .build();

    @Getter private Rotation3f look;

    protected CameraCameraKeyframe() {
    }

    public CameraCameraKeyframe(
        @Nonnull Transform transform,
        @Nullable String title,
        @Nullable String notes,
        @Nullable Float duration,
        @Nullable EasingType easing,
        @Nullable Float fov,
        @Nullable DepthOfFieldSettingsAsset dof
    ) {
        super(transform, title, notes, duration, easing, fov, dof);
        this.look = transform.getRotation();
    }

    public Rotation3f getLookRadians() {
        return new Rotation3f(
            (float) (Math.toRadians(look.x)),
            (float) (Math.toRadians(look.y)),
            (float) (Math.toRadians(look.z))
        );
    }
}
