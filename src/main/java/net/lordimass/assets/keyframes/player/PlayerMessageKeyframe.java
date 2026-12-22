package net.lordimass.assets.keyframes.player;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.Message;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;

public class PlayerMessageKeyframe extends PlayerSequenceKeyframe {
    @Nonnull
    public static final BuilderCodec<@NotNull PlayerMessageKeyframe> CODEC = BuilderCodec
        .builder(PlayerMessageKeyframe.class, PlayerMessageKeyframe::new, PlayerSequenceKeyframe.ABSTRACT_CODEC)
        .documentation("Send a message to the target player in game chat.")
        .appendInherited(new KeyedCodec<>("Message", Codec.STRING),
            (c, v) -> c.message = v,
            c -> c.message,
            (a, b) -> a.message = b.message
        )
        .documentation("The message to send to this player. Supports translation keys")
        .add()
        .build();

    @Getter String message;

    public PlayerMessageKeyframe() {}

    @Override
    public void runInternal(SequenceContext ctx) {
        var translated = Message.translation(message);
        translated.getFormattedMessage().markupEnabled = true;

        withTargetPlayer(ctx).sendMessage(translated);
    }
}
