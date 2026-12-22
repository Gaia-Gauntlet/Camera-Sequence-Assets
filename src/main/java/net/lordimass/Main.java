package net.lordimass;

import com.creditor.Creditor;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.builtin.triggervolumes.effect.TriggerEffect;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.asset.HytaleAssetStore;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import net.lordimass.assets.*;
import net.lordimass.assets.keyframes.*;
import net.lordimass.assets.keyframes.camera.*;
import net.lordimass.assets.keyframes.player.*;
import net.lordimass.assets.keyframes.sequence.PlaySequenceKeyframe;
import net.lordimass.assets.sequences.CameraSequenceAsset;
import net.lordimass.assets.sequences.GlobalSequenceAsset;
import net.lordimass.assets.sequences.PlayerSequenceAsset;
import net.lordimass.assets.sequences.SequenceAsset;
import net.lordimass.command.SequenceCommand;
import net.lordimass.components.SequenceEphemeral;
import net.lordimass.components.TransformingComponent;
import net.lordimass.components.SequenceEntityComponent;
import net.lordimass.resources.WorldSequenceStore;
import net.lordimass.systems.TransformingEntitySystem;
import net.lordimass.tvEffects.TriggerSequenceEffect;

import java.util.logging.Level;

public class Main extends JavaPlugin {

    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public Main(JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void start() {
        LOGGER.at(Level.INFO).log("Starting Camera Sequence Assets!");

        Creditor.start(this);
    }

    @Override
    protected void setup() {
        LOGGER.at(Level.INFO).log("Setting up Camera Sequence Assets!");

        this.getAssetRegistry().register(
            HytaleAssetStore.builder(SequenceAsset.class, new DefaultAssetMap<>())
                .setPath(SequenceAsset.ASSET_PATH)
                .setCodec(SequenceAsset.CODEC)
                .setKeyFunction(SequenceAsset::getId)
                .build()
        );

        WorldSequenceStore.setResourceType(getEntityStoreRegistry().registerResource(
            WorldSequenceStore.class, WorldSequenceStore.ID, WorldSequenceStore.CODEC
        ));

        SequenceEphemeral.setComponentType(getEntityStoreRegistry().registerComponent(
            SequenceEphemeral.class, "SequenceEphemeral", SequenceEphemeral.CODEC));
        SequenceEntityComponent.setComponentType(getEntityStoreRegistry().registerComponent(
            SequenceEntityComponent.class, "SequenceEntity", SequenceEntityComponent.CODEC));
        TransformingComponent.setComponentType(getEntityStoreRegistry().registerComponent(
            TransformingComponent.class, "Transforming", TransformingComponent.CODEC));

        getEntityStoreRegistry().registerSystem(new TransformingEntitySystem());

        SequenceAsset.CODEC.register("Camera", CameraSequenceAsset.class, CameraSequenceAsset.CODEC);
        CameraSequenceKeyframe.CODEC.register("Camera", CameraCameraKeyframe.class, CameraCameraKeyframe.CODEC);
        CameraSequenceKeyframe.CODEC.register("CameraLookingAt", CameraLookingAtKeyframe.class, CameraLookingAtKeyframe.CODEC);
        CameraSequenceKeyframe.CODEC.register("Delay", CameraDelayKeyframe.class, CameraDelayKeyframe.CODEC);

        SequenceAsset.CODEC.register("Player", PlayerSequenceAsset.class, PlayerSequenceAsset.CODEC);
        PlayerSequenceKeyframe.CODEC.register("Delay", PlayerDelayKeyframe.class, PlayerDelayKeyframe.CODEC);
        PlayerSequenceKeyframe.CODEC.register("Message", PlayerMessageKeyframe.class, PlayerMessageKeyframe.CODEC);
        PlayerSequenceKeyframe.CODEC.register("Music", PlayerMusicKeyframe.class, PlayerMusicKeyframe.CODEC);
        PlayerSequenceKeyframe.CODEC.register("SoundEvent", PlayerSoundEventKeyframe.class, PlayerSoundEventKeyframe.CODEC);
        PlayerSequenceKeyframe.CODEC.register("SpawnParticle", PlayerSpawnParticleKeyframe.class, PlayerSpawnParticleKeyframe.CODEC);
        PlayerSequenceKeyframe.CODEC.register("Teleport", PlayerTeleportKeyframe.class, PlayerTeleportKeyframe.CODEC);
        PlayerSequenceKeyframe.CODEC.register("TeleportHistory", PlayerTeleportHistoryKeyframe.class, PlayerTeleportHistoryKeyframe.CODEC);

//        SequenceAsset.CODEC.register("Global", GlobalSequenceAsset.class, GlobalSequenceAsset.CODEC);
//        GlobalKeyframe.CODEC.register("Delay", DelayKeyframe.class, DelayKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("Message", PlayerMessageKeyframe.class, PlayerMessageKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("SoundEvent", PlayerSoundEventKeyframe.class, PlayerSoundEventKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("SpawnNpc", GlobalSpawnNpcKeyframe.class, GlobalSpawnNpcKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("RemoveNPC", GlobalRemoveNpcKeyframe.class, GlobalRemoveNpcKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("TransformNpc", GlobalTransformNpcKeyframe.class, GlobalTransformNpcKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("PlaySequence", PlaySequenceKeyframe.class, PlaySequenceKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("NpcAnimation", GlobalNpcAnimationKeyframe.class, GlobalNpcAnimationKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("TeleportPlayer", PlayerTeleportKeyframe.class, PlayerTeleportKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("TeleportPlayerHistory", PlayerTeleportHistoryKeyframe.class, PlayerTeleportHistoryKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("SpawnParticle", PlayerSpawnParticleKeyframe.class, PlayerSpawnParticleKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("Weather", GlobalWeatherKeyframe.class, GlobalWeatherKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("Music", PlayerMusicKeyframe.class, PlayerMusicKeyframe.CODEC);
//        GlobalKeyframe.CODEC.register("Prefab", GlobalPrefabKeyframe.class, GlobalPrefabKeyframe.CODEC);


//        SequenceKeyframe.CODEC.register("Message", PlayerMessageKeyframe.class, PlayerMessageKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("SoundEvent", PlayerSoundEventKeyframe.class, PlayerSoundEventKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("PlaySequence", PlaySequenceKeyframe.class, PlaySequenceKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("SpawnNpc", GlobalSpawnNpcKeyframe.class, GlobalSpawnNpcKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("RemoveNPC", GlobalRemoveNpcKeyframe.class, GlobalRemoveNpcKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("TransformNpc", GlobalTransformNpcKeyframe.class, GlobalTransformNpcKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("TeleportPlayer", PlayerTeleportKeyframe.class, PlayerTeleportKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("TeleportPlayerHistory", PlayerTeleportHistoryKeyframe.class, PlayerTeleportHistoryKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("SpawnParticle", PlayerSpawnParticleKeyframe.class, PlayerSpawnParticleKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("Weather", GlobalWeatherKeyframe.class, GlobalWeatherKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("Music", PlayerMusicKeyframe.class, PlayerMusicKeyframe.CODEC);
//        SequenceKeyframe.CODEC.register("Prefab", GlobalPrefabKeyframe.class, GlobalPrefabKeyframe.CODEC);

        DepthOfFieldSettingsAsset.register(this);

        var commandRegistry = getCommandRegistry();
        commandRegistry.registerCommand(new SequenceCommand());
        TriggerEffect.CODEC.register("TriggerSequence", TriggerSequenceEffect.class, TriggerSequenceEffect.CODEC);
        Creditor.setup(this);
    }

    @Override
    protected void shutdown() {
        LOGGER.at(Level.INFO).log("Shutting down Camera Sequence Assets!");
    }
}
