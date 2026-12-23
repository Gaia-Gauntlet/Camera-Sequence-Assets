package net.lordimass.assets.sequences;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.schema.SchemaContext;
import com.hypixel.hytale.codec.schema.config.Schema;
import com.hypixel.hytale.codec.validation.ValidationResults;
import com.hypixel.hytale.codec.validation.Validator;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.protocol.CameraSequenceFlags;
import com.hypixel.hytale.server.core.modules.camera.CameraKeyframeBuilder;
import com.hypixel.hytale.server.core.modules.camera.CameraSequenceBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.keyframes.camera.CameraCameraKeyframe;
import net.lordimass.assets.keyframes.camera.CameraKeyframe;
import net.lordimass.assets.keyframes.camera.CameraLookingAtKeyframe;
import net.lordimass.assets.keyframes.camera.CameraSequenceKeyframe;
import net.lordimass.utils.VoiceUtils;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;

import static net.lordimass.assets.keyframes.camera.utils.CameraBuilderUtils.*;
import static net.lordimass.utils.UiUtils.hideUI;
import static net.lordimass.utils.UiUtils.showUI;

public class CameraSequenceAsset extends SequenceAsset {
    @Nonnull
    public static final BuilderCodec<@NotNull CameraSequenceAsset> CODEC = BuilderCodec.builder(
            CameraSequenceAsset.class,
            CameraSequenceAsset::new
        )
        .appendInherited(new KeyedCodec<>("Keyframes", new ArrayCodec<>(CameraSequenceKeyframe.CODEC, CameraSequenceKeyframe[]::new)),
            (asset, keyframes) -> asset.keyframes = keyframes,
            asset -> asset.keyframes,
            (a, b) -> a.keyframes = b.keyframes
        )
        .addValidator(Validators.nonNull())
        .add()
        .appendInherited(new KeyedCodec<>("BaseFov", Codec.FLOAT),
            (asset, baseFov) -> asset.baseFov = baseFov,
            CameraSequenceAsset::getBaseFov,
            (a, b) -> a.baseFov = b.baseFov
        )
        .add()
        .appendInherited(new KeyedCodec<>("HideUi", Codec.BOOLEAN),
            (asset, hideUI) -> asset.hideUI = hideUI,
            CameraSequenceAsset::isHideUI,
            (a, b) -> a.hideUI = b.hideUI
        )
        .documentation("Whether the rest of the UI should be hidden while the sequence is playing.")
        .add()
        .appendInherited(new KeyedCodec<>("DisableVoice", Codec.BOOLEAN),
            (asset, disableVoice) -> asset.disableVoice = disableVoice,
            CameraSequenceAsset::isDisableVoice,
            (a, b) -> a.disableVoice = b.disableVoice)
        .documentation("Whether the player's voice chat should be disabled while the sequence is playing.")
        .add()
        .appendInherited(new KeyedCodec<>("LockInput", Codec.BOOLEAN),
            (asset, lockInput) -> asset.lockInput = lockInput,
            CameraSequenceAsset::isLockInput,
            (a, b) -> a.lockInput = b.lockInput)
        .add()
        .appendInherited(new KeyedCodec<>("HideLocalPlayer", Codec.BOOLEAN),
            (asset, hideLocalPlayer) -> asset.hideLocalPlayer = hideLocalPlayer,
            CameraSequenceAsset::isHideLocalPlayer,
            (a, b) -> a.hideLocalPlayer = b.hideLocalPlayer)
        .add()
        .appendInherited(new KeyedCodec<>("ReturnToGameplayCameraOnEnd", Codec.BOOLEAN),
            (asset, returnToGameplayCameraOnEnd) -> asset.returnToGameplayCameraOnEnd = returnToGameplayCameraOnEnd,
            CameraSequenceAsset::isReturnToGameplayCameraOnEnd,
            (a, b) -> a.returnToGameplayCameraOnEnd = b.returnToGameplayCameraOnEnd)
        .add()
        .build();

    public static Validator<String> VALIDATOR = new Validator<>() {
        @Override
        public void accept(String s, ValidationResults results) {
            var seq = SequenceAsset.getAssetMap().getAsset(s);
            if (!(seq instanceof CameraSequenceAsset)) results
                .fail("Must be a Camera sequence!");
        }
        @Override
        public void updateSchema(SchemaContext context, Schema target) {}
    };

    @Getter private CameraSequenceKeyframe[] keyframes = new CameraSequenceKeyframe[0];

    @Getter private Float baseFov;
    @Getter private boolean hideUI = true;
    @Getter private boolean lockInput = true;
    @Getter private boolean hideLocalPlayer = true;
    @Getter private boolean returnToGameplayCameraOnEnd = true;
    @Getter private boolean disableVoice = true;

    public CameraSequenceAsset() {
        super();
    }

    public CameraSequenceAsset(
        @Nonnull String id,
        @Nonnull CameraSequenceKeyframe[] keyframes,
        @Nullable Float baseFov,
        boolean hideUI,
        boolean disableVoice
    ) {
        super(id);
        this.keyframes = keyframes;
        this.baseFov = baseFov != null ? baseFov : 60;
        this.hideUI = hideUI;
        this.disableVoice = disableVoice;
    }

    @Override
    public void play(@NonNull SequenceContext ctx, @Nullable Runnable onComplete) {
        if (ctx.targetPlayer() == null) throw new IllegalArgumentException(
            "targetPlayer cannot be null for Camera sequence");

        if (hideUI) hideUI(ctx.targetPlayer());
        if (disableVoice) VoiceUtils.disableVoice(ctx.targetPlayer());

        Consumer<PlayerRef> wrappedOnComplete = playerRef -> {
            if (hideUI) showUI(playerRef);
            if (disableVoice) VoiceUtils.enableVoice(playerRef);
            if (onComplete != null) onComplete.run();
        };

        if (keyframes.length == 0) wrappedOnComplete.accept(ctx.targetPlayer());

        buildSequenceBuilder(ctx.targetPlayer(), wrappedOnComplete)
            .sendTo(ctx.targetPlayer());
    }

    public void addKeyframe(CameraSequenceKeyframe keyframe) {
        var updated = Arrays.copyOf(keyframes, keyframes.length + 1);
        updated[keyframes.length] = keyframe;
        keyframes = updated;
    }

    public void removeKeyframe(int keyframe) {
        keyframes[keyframe] = null;
        var listFrames = new ArrayList<>(Arrays.stream((CameraKeyframe[]) keyframes).toList());
        listFrames.remove(keyframe);
        this.keyframes = listFrames.toArray(new CameraKeyframe[keyframes.length - 1]);
    }

    /**
     * Build the camera sequence builder object with all the keyframes.
     * WARNING: If <code>HideUI</code> is enabled, this will not take effect here.
     */
    private CameraSequenceBuilder buildSequenceBuilder(@Nullable PlayerRef playerRef, Consumer<PlayerRef> onComplete) {
        CameraSequenceBuilder seqBuilder = new CameraSequenceBuilder()
            .baseFov(baseFov)
            .onComplete(onComplete);

        CameraKeyframeBuilder prevKeyframeBuilder = null;
        for (var keyframe : keyframes) {
            // Add a dud frame for non-camera frames to ensure future frames still line up
            if (!(keyframe instanceof CameraKeyframe camFrame)) {
                if (prevKeyframeBuilder != null && keyframe.getDurationSeconds() != 0 && keyframe.isWaitForCompletion()) {
                    var frame = cloneKeyframeWithDuration(
                        prevKeyframeBuilder,
                        (float) keyframe.getDurationSeconds()
                    );
                    seqBuilder.keyframe(frame);
                }
                continue;
            }

            CameraKeyframeBuilder keyframeBuilder = new CameraKeyframeBuilder(
                (float) camFrame.getDurationSeconds(),
                camFrame.getEasing()
            ).position(getPositionForFrame(camFrame, playerRef));

            if (camFrame.getFov() != null) keyframeBuilder.fov(camFrame.getFov());
            if (camFrame.getDepthOfFieldSettingsAsset() != null)
                keyframeBuilder.depthOfField(camFrame.getDepthOfFieldSettingsAsset().getDepthOfFieldSettings());
            if (camFrame instanceof CameraCameraKeyframe) {
                var look = getLookForFrame((CameraCameraKeyframe) camFrame, playerRef);

                keyframeBuilder = keyframeBuilder
                    .look(look);
                seqBuilder = seqBuilder.keyframe(keyframeBuilder);
            } else if (camFrame instanceof CameraLookingAtKeyframe) {
                var lookAtPoint = getLookAtPointForFrame((CameraLookingAtKeyframe) camFrame, playerRef);
                keyframeBuilder = keyframeBuilder
                    .lookAt(lookAtPoint);
                seqBuilder = seqBuilder.keyframe(keyframeBuilder);
            }
            prevKeyframeBuilder = keyframeBuilder;
        }

        if (lockInput) seqBuilder.addFlag(CameraSequenceFlags.LockInput);
        if (hideLocalPlayer) seqBuilder.addFlag(CameraSequenceFlags.HideLocalPlayer);
        if (returnToGameplayCameraOnEnd) seqBuilder.addFlag(CameraSequenceFlags.ReturnToGameplayCameraOnEnd);

        return seqBuilder;
    }

    public CameraSequenceAsset clone() {
        return new CameraSequenceAsset(id, keyframes, baseFov, hideUI, disableVoice);
    }
}
