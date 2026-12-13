package xyz.bluspring.unitytranslate.config

import xyz.bluspring.sunset.SunsetConfig
import xyz.bluspring.unitytranslate.api.v2.config.ConfigHolder
import xyz.bluspring.unitytranslate.config.values.HiddenConfigValue

@JvmRecord
data class SunsetConfigHolder(
    val config: SunsetConfig,
) : ConfigHolder {
    override fun load() {
        this.config.load()
    }

    override fun save() {
        this.config.save()
    }

    override fun resetAllToDefault() {
        for (value in config.rootCategory.value) {
            if (value is HiddenConfigValue)
                continue

            value.resetToDefault()
        }
    }
}
