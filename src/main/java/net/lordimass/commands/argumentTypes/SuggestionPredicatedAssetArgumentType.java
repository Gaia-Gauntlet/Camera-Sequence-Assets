package net.lordimass.commands.argumentTypes;

import com.hypixel.hytale.assetstore.AssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.command.system.arguments.types.AssetArgumentType;
import com.hypixel.hytale.server.core.command.system.suggestion.SuggestionResult;
import com.hypixel.hytale.server.core.command.system.suggestion.SuggestionUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lombok.NonNull;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.function.Predicate;

public class SuggestionPredicatedAssetArgumentType<DataType extends JsonAssetWithMap<String, M>, M extends AssetMap<String, DataType>> extends AssetArgumentType<DataType, M> {
    private final Predicate<DataType> predicate;

    public SuggestionPredicatedAssetArgumentType(
        String name,
        Class<DataType> type,
        @Nonnull String argumentUsage,
        @NonNull Predicate<DataType> predicate
    ) {
        super(name, type, argumentUsage);
        this.predicate = predicate;
    }

    public SuggestionPredicatedAssetArgumentType(
        String name,
        Class<DataType> type,
        @Nonnull String argumentUsage
    ) {
        super(name, type, argumentUsage);
        this.predicate = _ -> true;
    }

    @Override
    public void suggest(@Nonnull CommandSender sender, @Nonnull String textAlreadyEntered, int numParametersTyped, @Nonnull SuggestionResult result) {
        final var keys = getAssetMap().getAssetMap().keySet();
        final List<String> candidates = new ObjectArrayList<>(keys.size());
        for (final var key : keys) {
            var asset = getAssetMap().getAssetMap().get(key);
            if (!predicate.test(asset)) continue;
            candidates.add(key);
        }
        SuggestionUtil.suggestFiltered(candidates, textAlreadyEntered, result);
    }
}
