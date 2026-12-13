package xyz.bluspring.unitytranslate.hacks;

import xyz.bluspring.sunset.SunsetConfig;
import xyz.bluspring.sunset.values.ConfigCategory;

// From me knowing Kotlin *too* well.....
// Also, past me deciding to be smart about things.
@SuppressWarnings("KotlinInternalInJava") // nope, fuck you :]
public class SunsetHacks {
    public static SunsetConfig.CategoryBuilder createBuilder(String id) {
        return new SunsetConfig.CategoryBuilder(id);
    }

    public static ConfigCategory build(SunsetConfig.CategoryBuilder builder) {
        return builder.build$sunset_config();
    }
}
