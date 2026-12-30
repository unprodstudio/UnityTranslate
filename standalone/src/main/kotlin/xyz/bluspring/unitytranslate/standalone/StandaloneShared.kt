package xyz.bluspring.unitytranslate.standalone

import com.google.gson.JsonParser
import xyz.bluspring.unitytranslate.shared.Metadata

object StandaloneShared {
    val metadata = Metadata.parse(JsonParser.parseString(this::class.java.getResource("/metadata.json")!!.readText()).asJsonObject)
}
