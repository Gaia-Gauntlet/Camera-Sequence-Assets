package net.lordimass.assets.keyframes.global;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.lookup.CodecMapCodec;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.SequenceKeyframe;

import javax.annotation.Nullable;

public abstract class GlobalKeyframe extends SequenceKeyframe {

    public static CodecMapCodec<GlobalKeyframe> CODEC = new CodecMapCodec<>();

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

    public void run(SequenceContext ctx, @Nullable Runnable onCompletion) {
        runInternal(ctx);
        if (onCompletion != null) onCompletion.run();
    };

    public abstract void runInternal(SequenceContext ctx);
}
