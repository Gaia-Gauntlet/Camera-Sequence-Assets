package net.lordimass.assets.keyframes.camera;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.lookup.CodecMapCodec;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;
import org.jspecify.annotations.Nullable;

public abstract class CameraSequenceKeyframe extends SequenceKeyframe {
    public static CodecMapCodec<CameraSequenceKeyframe> CODEC = new CodecMapCodec<>();

    public static BuilderCodec<CameraSequenceKeyframe> ABSTRACT_CODEC = BuilderCodec
        .abstractBuilder(CameraSequenceKeyframe.class, SequenceKeyframe.ABSTRACT_CODEC)
        .documentation("A special keyframe which can be played by a camera sequence. A camera " +
            "sequence keyframe's \"run\" method is never called.")
        .build();

    public CameraSequenceKeyframe() {
        super();
    }

    public CameraSequenceKeyframe(String notes) {
        super(notes);
    }

    @Override
    public void run(SequenceContext ctx, @Nullable Runnable onCompletion) {}
}
