package net.lordimass.assets.keyframes.global;

import com.hypixel.hytale.builtin.weather.resources.WeatherResource;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.server.core.asset.type.weather.config.Weather;
import com.hypixel.hytale.server.core.universe.world.WorldConfig;
import lombok.Getter;
import net.lordimass.assets.keyframes.SequenceContext;
import org.jspecify.annotations.Nullable;

public class GlobalWeatherKeyframe extends GlobalKeyframe {
    public static final BuilderCodec<GlobalWeatherKeyframe> CODEC = BuilderCodec
        .builder(GlobalWeatherKeyframe.class, GlobalWeatherKeyframe::new, GlobalKeyframe.ABSTRACT_CODEC)
        .appendInherited(new KeyedCodec<>("Weather", Codec.STRING),
            (c, v) -> c.weather = v,
            c -> c.weather,
            (a, b) -> a.weather = b.weather)
        .addValidatorLate(Weather.VALIDATOR_CACHE.getValidator()::late)
        .add()
        .build();

    @Getter private String weather;

    @Override
    public void runInternal(SequenceContext ctx) {
        var world = ctx.world();
        var store = world.getEntityStore().getStore();
        WeatherResource weatherResource = store.getResource(WeatherResource.getResourceType());
        weatherResource.setForcedWeather(weather);
        WorldConfig config = world.getWorldConfig();
        config.setForcedWeather(weather);
        config.markChanged();
    }
}
