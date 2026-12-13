package xyz.bluspring.unitytranslate.api.v2.config

interface ConfigHolder {
    fun save()
    fun load()
    fun resetAllToDefault()
}
