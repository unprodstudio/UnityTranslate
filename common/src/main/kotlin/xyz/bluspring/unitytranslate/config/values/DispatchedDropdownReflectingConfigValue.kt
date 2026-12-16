package xyz.bluspring.unitytranslate.config.values

import com.mojang.serialization.Codec
import xyz.bluspring.sunset.values.ConfigValue
import xyz.bluspring.sunset.values.ReflectingConfigValue
import xyz.bluspring.unitytranslate.api.v2.config.ConfigBuilder
import xyz.bluspring.unitytranslate.api.v2.config.DispatchedDropdownConfigValueBuilder
import xyz.bluspring.unitytranslate.config.builders.SunsetWrappedConfigBuilder
import xyz.bluspring.unitytranslate.hacks.SunsetHacks
import xyz.bluspring.unitytranslate.util.OrderedEntry
import kotlin.reflect.KMutableProperty

open class DispatchedDropdownReflectingConfigValue<T : Any>(id: String, codec: Codec<T>, property: KMutableProperty<T>, owner: Any? = null, val typeGetter: (T) -> String, dispatcher: DispatchedDropdownConfigValueBuilder<T>.() -> Unit) : ReflectingConfigValue<T>(id, codec, property, owner), DispatchedDropdownConfigValueBuilder<T>, ValuesWrappingConfigValue {
    val values: List<T>
        field = mutableListOf<T>()

    var wrappedValue: OrderedEntry<T>
        get() {
            val value = this.value
            val index = this.values.indexOf(value)

            return OrderedEntry(value, index)
        }
        set(value) {
            this.value = value.value
        }

    private val valuesByType = mutableMapOf<String, Lazy<List<ConfigValue<*>>>>()
    override val configValues: List<ConfigValue<*>>
        get() = this.valuesByType[this.typeGetter(this.value)]?.value ?: emptyList()

    init {
        dispatcher(this)
    }

    override fun <U : T> value(
        default: () -> U,
        builder: ConfigBuilder.(U) -> Unit
    ) {
        val value = default()
        this.values.add(value)

        val type = this.typeGetter(value)
        this.valuesByType[type] = lazy {
            val configBuilder = SunsetWrappedConfigBuilder(SunsetHacks.createBuilder("${this.fullId}.$type"))
            builder(configBuilder, value)

            val category = SunsetHacks.build(configBuilder.wrapped)
            category.value
        }
    }
}
