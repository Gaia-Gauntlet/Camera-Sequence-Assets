package net.lordimass.assets.keyframes.camera;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.math.vector.Vector3dUtil;
import com.hypixel.hytale.protocol.EasingType;
import lombok.Getter;
import net.lordimass.assets.DepthOfFieldSettingsAsset;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static net.lordimass.utils.TransformUtils.EASING_CODEC;

public abstract class CameraKeyframe extends CameraSequenceKeyframe {
    @Nonnull public static final BuilderCodec<@NotNull CameraKeyframe> ABSTRACT_CODEC = BuilderCodec
        .abstractBuilder(CameraKeyframe.class, CameraSequenceKeyframe.ABSTRACT_CODEC)
        .appendInherited(new KeyedCodec<>("Position", Vector3dUtil.CODEC),
            (keyframe, position) -> keyframe.position = position,
            CameraKeyframe::getPosition,
            (cameraKeyframe, parent) -> cameraKeyframe.position = parent.position
        )
        .addValidator(Validators.nonNull())
        .documentation("The position the camera should have moved to by the end of this keyframe.")
        .add()
        .appendInherited(new KeyedCodec<>("Duration", Codec.DOUBLE),
            (keyframe, duration) -> keyframe.durationSeconds = duration == null ? 0 : duration,
            CameraKeyframe::getDurationSeconds,
            (cameraKeyframe, parent) -> cameraKeyframe.durationSeconds = parent.durationSeconds
        )
        .documentation("The length of time this keyframe should take, in seconds.")
        .add()
        .appendInherited(new KeyedCodec<>("Easing", EASING_CODEC),
            (keyframe, easing) -> keyframe.easing = easing == null ? EasingType.Linear : easing,
            CameraKeyframe::getEasing,
            (cameraKeyframe, parent) -> cameraKeyframe.easing = parent.easing
        )
        .documentation("The type of camera easing that should be used.")
        .add()
        .appendInherited(new KeyedCodec<>("Fov", Codec.FLOAT),
            (keyframe, fov) -> keyframe.fov = fov,
            CameraKeyframe::getFov,
            (cameraKeyframe, parent) -> cameraKeyframe.fov = parent.fov
        )
        .documentation("The FOV the camera should have moved to by the end of this keyframe.")
        .add()
        .appendInherited(new KeyedCodec<>("RelativeToPlayer", Codec.BOOLEAN),
            (keyframe, relativeToPlayer) -> keyframe.relativeToPlayer = relativeToPlayer,
            CameraKeyframe::isRelativeToPlayer,
            (cameraKeyframe, parent) -> cameraKeyframe.relativeToPlayer = parent.relativeToPlayer
        )
        .documentation("Whether the position and rotation should be relative to the player's current view, or global.")
        .add()
        .append(new KeyedCodec<>("DepthOfFieldSettings", DepthOfFieldSettingsAsset.CHILD_ASSET_CODEC),
            (keyframe, depthOfFieldSettingsAsset) -> keyframe.depthOfFieldSettingsAsset = depthOfFieldSettingsAsset,
            keyframe -> keyframe.depthOfFieldSettingsAsset
        )
        .documentation("Settings related to the depth of field effect.")
        .add()
        .build();

    @Getter private Vector3d position;
    @Getter private double durationSeconds = 3;
    @Getter private EasingType easing = EasingType.Linear;
    @Getter private Float fov = 70f;
    @Getter private boolean relativeToPlayer = false;
    private String depthOfFieldSettingsAsset;

    public CameraKeyframe() {}

    public CameraKeyframe(
        @Nonnull Transform transform,
        @Nullable String title,
        @Nullable String notes,
        @Nullable Float duration,
        @Nullable EasingType easing,
        @Nullable Float fov,
        @Nullable DepthOfFieldSettingsAsset dof
    ) {
        super(title, notes);
        this.position = transform.getPosition();
        this.relativeToPlayer = false;
        this.durationSeconds = duration != null ? duration : 3;
        this.easing = easing != null ? easing : EasingType.Linear;
        this.fov = fov != null ? fov : 70f;
        this.depthOfFieldSettingsAsset = dof != null ? dof.getId() : null;
    }

    public DepthOfFieldSettingsAsset getDepthOfFieldSettingsAsset() {
        if (this.depthOfFieldSettingsAsset == null) return null;
        return DepthOfFieldSettingsAsset.getAssetMap().getAsset(this.depthOfFieldSettingsAsset);
    }
}
