package xyz.bluspring.unitytranslate.config

import com.mojang.serialization.MapCodec
import xyz.bluspring.unitytranslate.api.v2.config.ConfigBuilder
import xyz.bluspring.unitytranslate.api.v2.display.LanguageDisplay

@JvmRecord
data class LanguageDisplayData<T : LanguageDisplay>(
    val codec: MapCodec<T>,
    val defaultGetter: () -> T,
    val configBuilder: ConfigBuilder.(T) -> Unit,
)
