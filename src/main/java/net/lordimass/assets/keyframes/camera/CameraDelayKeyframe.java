package net.lordimass.assets.keyframes.camera;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import lombok.Getter;
import lombok.NonNull;

public class CameraDelayKeyframe extends CameraSequenceKeyframe {
    @NonNull public static final BuilderCodec<@NonNull CameraDelayKeyframe> CODEC = BuilderCodec
        .builder(CameraDelayKeyframe.class, CameraDelayKeyframe::new, CameraSequenceKeyframe.ABSTRACT_CODEC)
        .appendInherited(new KeyedCodec<>("Duration", Codec.DOUBLE),
            (c, v) -> c.durationSeconds = v,
            c -> c.durationSeconds,
            (a, b) -> a.durationSeconds = b.durationSeconds)
        .add()
        .build();

    @Getter private double durationSeconds;
}
