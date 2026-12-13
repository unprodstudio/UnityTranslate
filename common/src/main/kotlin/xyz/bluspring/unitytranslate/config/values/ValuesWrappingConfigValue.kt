package xyz.bluspring.unitytranslate.config.values

import xyz.bluspring.sunset.values.ConfigValue

interface ValuesWrappingConfigValue {
    val configValues: List<ConfigValue<*>>
}
