package net.lordimass.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.EasingType;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.AssetModule;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.AssetArgumentType;
import com.hypixel.hytale.server.core.command.system.arguments.types.EnumArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.modules.singleplayer.SingleplayerModule;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import net.lordimass.assets.keyframes.camera.CameraCameraKeyframe;
import net.lordimass.assets.sequences.CameraSequenceAsset;
import net.lordimass.assets.DepthOfFieldSettingsAsset;
import net.lordimass.assets.sequences.SequenceAsset;
import net.lordimass.commands.argumentTypes.SuggestionPredicatedAssetArgumentType;
import net.lordimass.utils.TransformUtils;

import javax.annotation.Nonnull;
import java.awt.*;
import java.nio.file.Path;
import java.util.Map;

public class NewKeyframeCommand extends AbstractPlayerCommand {
    private final RequiredArg<SequenceAsset> sequenceArg = withRequiredArg("sequence",
        "The ID of the camera sequence asset to append the frame to",
        new SuggestionPredicatedAssetArgumentType<>(
            "CameraAsset",
            SequenceAsset.class,
            "Camera Asset",
            seq -> seq instanceof CameraSequenceAsset
        ));
    private final OptionalArg<String> commentsArg = withOptionalArg("comments",
        "Human readable notes to attack to the keyframe.",
        ArgTypes.STRING);
    private final OptionalArg<Float> durationArg = withOptionalArg("duration",
        "The length of time this keyframe should take, in seconds.",
        ArgTypes.FLOAT);
    private final OptionalArg<EasingType> easingArg = withOptionalArg("easing",
        "The type of camera easing that should be used.",
        new EnumArgumentType<>("EasingType", EasingType.class));
    private final OptionalArg<Float> fovArg = withOptionalArg("fov",
        "The FOV the camera should have moved to by the end of this keyframe.",
        ArgTypes.FLOAT);
    private final OptionalArg<DepthOfFieldSettingsAsset> depthOfFieldArg = withOptionalArg("depthoffield",
        "Depth of field preset effect.",
        new AssetArgumentType<>("DepthOfFieldAsset", DepthOfFieldSettingsAsset.class, "Depth of field asset"));
    private final OptionalArg<Integer> keyFrameArg = withOptionalArg("Keyframe",
        "Keyframe to overwrite",
        ArgTypes.INTEGER);


    public NewKeyframeCommand() {
        super("newkeyframe",
            "Append a new frame to a camera sequence at your current position."
        );
    }

    @Override
    protected void execute(@Nonnull CommandContext context,
            @Nonnull Store<EntityStore> store,
            @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef,
            @Nonnull World world) {

        var uncheckedSeq = sequenceArg.get(context);

        if (uncheckedSeq == null) {
            context.sendMessage(Message
                .raw("Couldn't find camera sequence '" + sequenceArg.get(context) + "'")
                .color(Color.RED));
            return;
        }
        if (!(uncheckedSeq instanceof CameraSequenceAsset seq)) {
            context.sendMessage(Message
                .raw("Sequence '" + sequenceArg.get(context) + "' is not a camera sequence.")
                .color(Color.RED));
            return;
        }

        // get the store
        var seqStore = SequenceAsset.getAssetStore();
        var seqName = seq.getId();
        var existingPackName = seqStore.getAssetMap().getAssetPack(seqName);
        assert existingPackName != null;
        var pack = AssetModule.get().getAssetPack(existingPackName);
        if (pack.isImmutable()) {
            context.sendMessage(Message
                .raw("Pack " + pack.getName() + " is immutable.")
                .color(Color.RED));
            return;
        }

        var comments = commentsArg.get(context);
        var duration = durationArg.get(context);
        var easing = easingArg.get(context);
        var fov = fovArg.get(context);
        var dof = depthOfFieldArg.get(context);

        var transform = TransformUtils.getEyeTransform(ref, store);
        var frame = keyFrameArg.get(context);
        var newKeyframe = new CameraCameraKeyframe(transform, comments, duration, easing, fov, dof);
        if (frame != null) {
            var frames = seq.getKeyframes();
            if (frame >= frames.length || frame < 0) {
                context.sendMessage(Message
                    .raw("Frame " + frame + " out of range for sequence of length " + frames.length));
                return;
            }
            frames[frame] = newKeyframe;
        } else {
            seq.addKeyframe(newKeyframe);
        }

        HytaleServer.get().getTaskScheduler().execute(() -> {
            try {
                seqStore.writeAssetToDisk(pack, Map.of(Path.of(seqName + ".json"), seq),
                        SingleplayerModule.isOwner(playerRef));
                context.sendMessage(Message
                    .translation("server.command.camerasequence.new.keyframe.success")
                    .param("keyframe", frame != null ? frame : seq.getKeyframes().length-1)
                    .param("assetName", seqName).color(Color.GREEN)
                );
            } catch (Exception exception) {
                LOGGER.atSevere().withCause(exception).log("Failed to save effect preset '%s'", seqName);
                context.sendMessage(Message
                    .translation("server.command.camerasequence.new.keyframe.fail")
                    .param("keyframe", frame != null ? frame : seq.getKeyframes().length-1)
                    .param("assetName", seqName)
                    .param("reason", exception.getMessage()).color(Color.RED)
                );
            }
        });
    }
}
