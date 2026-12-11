package xyz.bluspring.unitytranslate.shared

import xyz.bluspring.modernnetworking.api.v2.codec.CompositeCodecs
import xyz.bluspring.modernnetworking.api.v2.codec.NetworkCodecs
import xyz.bluspring.modernnetworking.api.v2.codec.NetworkCodecs.nullable

@JvmRecord
data class PlatformInfo(
    val name: String,
    val version: String,
    val gameVersion: String?,
) {
    companion object {
        @JvmField val NETWORK_CODEC = CompositeCodecs.composite(
            NetworkCodecs.STRING_UTF8, PlatformInfo::name,
            NetworkCodecs.STRING_UTF8, PlatformInfo::version,
            NetworkCodecs.STRING_UTF8.nullable(), PlatformInfo::gameVersion,
            ::PlatformInfo
        )
    }
}
