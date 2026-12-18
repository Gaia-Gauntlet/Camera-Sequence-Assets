package net.lordimass.assets.keyframes.camera;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.lookup.CodecMapCodec;
import net.lordimass.assets.keyframes.SequenceKeyframe;

public abstract class CameraSequenceKeyframe extends SequenceKeyframe {
    public static CodecMapCodec<CameraSequenceKeyframe> CODEC = new CodecMapCodec<>();

    public static BuilderCodec<CameraSequenceKeyframe> ABSTRACT_CODEC = BuilderCodec
        .abstractBuilder(CameraSequenceKeyframe.class, SequenceKeyframe.ABSTRACT_CODEC)
        .documentation("A keyframe which can be played by a camera sequence.")
        .build();

    public CameraSequenceKeyframe() {}

    public CameraSequenceKeyframe(String title, String notes) {
        super(title, notes);
    }
}
