package xyz.bluspring.unitytranslate.config.values

import xyz.bluspring.sunset.values.ConfigValue
import xyz.bluspring.unitytranslate.api.v2.config.ConfigHolder
import xyz.bluspring.unitytranslate.config.SunsetConfigHolder
import xyz.bluspring.unitytranslate.util.NonConfigValue
import kotlin.uuid.Uuid

class DelegatedConfigValue(val delegate: ConfigHolder) : NonConfigValue("delegated_${Uuid.generateV7()}"), ValuesWrappingConfigValue {
    override val configValues: List<ConfigValue<*>>
        get() = (this.delegate as SunsetConfigHolder).config.rootCategory.value

    override val showsName: Boolean = false
}
