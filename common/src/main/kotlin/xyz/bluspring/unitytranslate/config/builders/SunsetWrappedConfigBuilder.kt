package xyz.bluspring.unitytranslate.config.builders

import com.mojang.serialization.Codec
import xyz.bluspring.sunset.SunsetConfig
import xyz.bluspring.unitytranslate.api.v2.config.*
import xyz.bluspring.unitytranslate.api.v2.display.text.TextComponent
import xyz.bluspring.unitytranslate.api.v2.download.DownloadableEntry
import xyz.bluspring.unitytranslate.config.values.*
import kotlin.reflect.KMutableProperty

class SunsetWrappedConfigBuilder(val wrapped: SunsetConfig.CategoryBuilder) : ConfigBuilder {
    internal var validator: () -> Boolean = { true }

    override fun category(
        id: String,
        builder: ConfigBuilder.() -> Unit
    ) {
        this.wrapped.category(id) {
            SunsetWrappedConfigBuilder(this)
                .builder()
        }
    }

    override fun validator(validator: () -> Boolean) {
        this.validator = validator
    }

    override fun <T : Any> value(
        id: String,
        codec: Codec<T>,
        property: KMutableProperty<T>,
        owner: Any?,
        builder: ConfigValueBuilder<T>.() -> Unit
    ) {
        this.wrapped.custom(
            ValidatingReflectingConfigValue(
                id,
                codec,
                property,
                owner,
                ConfigValueBuilderImpl<T>(id).apply(builder)
            )
        )
    }

    override fun <T : Any> listValue(
        id: String,
        codec: Codec<T>,
        property: KMutableProperty<MutableList<T>>,
        owner: Any?,
        builder: ConfigValueBuilder<MutableList<T>>.() -> Unit
    ) {
        this.wrapped.custom(
            ValidatingReflectingListConfigValue(
                id,
                codec,
                property,
                owner,
                ConfigValueBuilderImpl<MutableList<T>>(id).apply(builder)
            )
        )
    }

    override fun integer(
        id: String,
        min: Int,
        max: Int,
        step: Int,
        property: KMutableProperty<Int>,
        owner: Any?,
        builder: ConfigValueBuilder<Int>.() -> Unit
    ) {
        this.wrapped.custom(
            ValidatingRangedConfigValue(
                id,
                Codec.intRange(min, max),
                property,
                owner,
                min,
                max,
                step,
                ConfigValueBuilderImpl<Int>(id).apply(builder)
            )
        )
    }

    override fun boolean(
        id: String,
        property: KMutableProperty<Boolean>,
        owner: Any?,
        builder: ConfigValueBuilder<Boolean>.() -> Unit
    ) {
        this.wrapped.custom(
            ValidatingReflectingConfigValue(
                id,
                Codec.BOOL,
                property,
                owner,
                ConfigValueBuilderImpl<Boolean>(id).apply(builder)
            )
        )
    }

    override fun float(
        id: String,
        min: Float,
        max: Float,
        step: Float,
        property: KMutableProperty<Float>,
        owner: Any?,
        builder: ConfigValueBuilder<Float>.() -> Unit
    ) {
        this.wrapped.custom(
            ValidatingRangedConfigValue(
                id,
                Codec.floatRange(min, max),
                property,
                owner,
                min,
                max,
                step,
                ConfigValueBuilderImpl<Float>(id).apply(builder)
            )
        )
    }

    override fun double(
        id: String,
        min: Double,
        max: Double,
        step: Double,
        property: KMutableProperty<Double>,
        owner: Any?,
        builder: ConfigValueBuilder<Double>.() -> Unit
    ) {
        this.wrapped.custom(
            ValidatingRangedConfigValue(
                id,
                Codec.doubleRange(min, max),
                property,
                owner,
                min,
                max,
                step,
                ConfigValueBuilderImpl<Double>(id).apply(builder)
            )
        )
    }

    override fun string(
        id: String,
        property: KMutableProperty<String>,
        owner: Any?,
        builder: ConfigValueBuilder<String>.() -> Unit
    ) {
        this.wrapped.custom(ValidatingReflectingConfigValue<String>(
            id, Codec.STRING, property, owner, ConfigValueBuilderImpl<String>(id).apply(builder)
        ))
    }

    override fun <T : NameProvidingEntry> dropdown(
        id: String,
        values: Collection<T>,
        codec: Codec<T>,
        property: KMutableProperty<T>,
        owner: Any?,
        builder: ConfigValueBuilder<T>.() -> Unit
    ) {
        this.wrapped.custom(
            DropdownValidatingReflectingConfigValue(
                id,
                values,
                codec,
                property,
                owner,
                ConfigValueBuilderImpl<T>(id).apply(builder)
            )
        )
    }

    override fun <T> downloadableDropdown(
        id: String,
        values: Collection<T>,
        codec: Codec<T>,
        property: KMutableProperty<T>,
        owner: Any?,
        builder: ConfigValueBuilder<T>.() -> Unit
    ) where T : DownloadableEntry, T : NameProvidingEntry {
        this.wrapped.custom(
            DownloadableDropdownValidatingReflectingConfigValue(
                id,
                values,
                codec,
                property,
                owner,
                ConfigValueBuilderImpl<T>(id).apply(builder)
            )
        )
    }

    override fun button(id: String, builder: ConfigButtonBuilder.() -> Unit) {
        this.wrapped.custom(
            ButtonConfigValue(id, ConfigButtonBuilderImpl(id).apply(builder))
        )
    }

    override fun separator() {
        this.wrapped.custom(SeparatorConfigValue())
    }

    override fun label(id: String, builder: ConfigValueBuilder<Unit>.() -> Unit) {
        this.wrapped.custom(UnitConfigValue(id, ConfigValueBuilderImpl<Unit>(id).apply(builder)))
    }

    override fun intColor(
        id: String,
        property: KMutableProperty<Int>,
        owner: Any?,
        builder: ConfigValueBuilder<Int>.() -> Unit
    ) {
        this.wrapped.custom(IntColorConfigValue(id, property, owner, ConfigValueBuilderImpl<Int>(id).apply {
            formatting {
                TextComponent.literal("#%08x".format(it))
            }
        }.apply(builder)))
    }

    override fun <T : Any> dispatchedDropdown(
        id: String,
        codec: Codec<T>,
        typeGetter: (T) -> String,
        property: KMutableProperty<T>,
        owner: Any?,
        builder: DispatchedDropdownConfigValueBuilder<T>.() -> Unit
    ) {
        this.wrapped.custom(DispatchedDropdownReflectingConfigValue(id, codec, property, owner, typeGetter, builder))
    }

    override fun delegate(holder: ConfigHolder) {
        this.wrapped.custom(DelegatedConfigValue(holder))
    }
}
