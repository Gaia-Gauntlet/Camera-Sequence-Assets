package net.lordimass.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractTargetPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import net.lordimass.assets.keyframes.SequenceContext;
import net.lordimass.assets.sequences.SequenceAsset;
import net.lordimass.commands.argumentTypes.SuggestionPredicatedAssetArgumentType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.awt.*;

public class SequenceCommand extends AbstractTargetPlayerCommand {
    final RequiredArg<SequenceAsset> sequenceArg = withRequiredArg("sequence", "The ID of the sequence asset to play back",
        new SuggestionPredicatedAssetArgumentType<>(
            "SequenceAsset",
            SequenceAsset.class,
            "Sequence Asset",
            SequenceAsset::isImportant));

    public SequenceCommand() {
        super("sequence", "Play back a camera sequence asset.");
        this.addAliases("cinematic", "camerasequence");

        addSubCommand(new NewKeyframeCommand());
        addSubCommand(new RemoveKeyframeCommand());
    }

    @Override
    protected void execute(@Nonnull CommandContext commandContext, @Nullable Ref<EntityStore> sourceRef,
            @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef,
            @Nonnull World world, @Nonnull Store<EntityStore> store) {

        var seq = sequenceArg.get(commandContext);
        if (seq == null) {
            commandContext.sendMessage(Message
                .raw("Couldn't find sequence '" + sequenceArg.get(commandContext).getId() + "'")
                .color(Color.RED));
            return;
        }

        seq.play(new SequenceContext(world, playerRef));
    }
}
