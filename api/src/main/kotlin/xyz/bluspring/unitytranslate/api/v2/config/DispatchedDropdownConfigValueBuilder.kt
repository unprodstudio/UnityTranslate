package xyz.bluspring.unitytranslate.api.v2.config

interface DispatchedDropdownConfigValueBuilder<T> {
    fun <U : T> value(default: U) {
        value({ default })
    }
    fun <U : T> value(default: () -> U, builder: ConfigBuilder.(U) -> Unit = {})
}
