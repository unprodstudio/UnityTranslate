package xyz.bluspring.unitytranslate.config.values

import xyz.bluspring.sunset.values.ConfigValue

interface ValuesWrappingConfigValue {
    val showsName: Boolean
        get() = true
    val configValues: List<ConfigValue<*>>
}
