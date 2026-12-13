package xyz.bluspring.unitytranslate.hacks;

import java.util.List;

import xyz.bluspring.sunset.SunsetConfig;
import xyz.bluspring.sunset.values.ConfigValue;

// From me knowing Kotlin *too* well.....
// Also, past me deciding to be smart about things.
public class SunsetHacks {
    public static SunsetConfig.CategoryBuilder createBuilder(String id) {
        return new SunsetConfig.CategoryBuilder(id);
    }

    public static List<ConfigValue<?>> getConfigValues(SunsetConfig.CategoryBuilder builder) {
        //noinspection KotlinInternalInJava // nope fuck you :]
        return builder.getValues$sunset_config();
    }
}
