package net.lordimass.assets.keyframes;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.lookup.CodecMapCodec;
import lombok.Getter;

import javax.annotation.Nullable;

public abstract class GlobalKeyframe extends SequenceKeyframe {

    public static CodecMapCodec<SequenceKeyframe> CODEC = new CodecMapCodec<>();

    public static BuilderCodec<GlobalKeyframe> ABSTRACT_CODEC = BuilderCodec
        .abstractBuilder(GlobalKeyframe.class, SequenceKeyframe.ABSTRACT_CODEC)
        .appendInherited(new KeyedCodec<>("Enabled", Codec.BOOLEAN),
            (keyframe, enabled) -> keyframe.enabled = enabled,
            GlobalKeyframe::isEnabled,
            (cameraKeyframe, parent) -> cameraKeyframe.enabled = parent.enabled
        )
        .add()
        .build();

    @Getter boolean enabled = true;

    abstract public void run(SequenceContext context, @Nullable Runnable onCompletion);

    public void run(SequenceContext context) {
        run(context, null);
    }
}
