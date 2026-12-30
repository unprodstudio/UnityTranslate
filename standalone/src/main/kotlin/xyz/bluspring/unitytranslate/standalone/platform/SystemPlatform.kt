package xyz.bluspring.unitytranslate.standalone.platform

import net.minecraft.util.Util

enum class SystemPlatform(val platformName: String) {
    LINUX("linux"),
    SOLARIS("solaris"),
    WINDOWS("windows"),
    MAC("mac"),
    UNKNOWN("unknown"),
    ;
    
    companion object {
        val current: SystemPlatform
            get() {
                val osName = System.getProperty("os.name").lowercase()
                return if (osName.contains("win"))
                    WINDOWS
                else if (osName.contains("mac"))
                    MAC
                else if (osName.contains("solaris") || osName.contains("sunos"))
                    SOLARIS
                else if (osName.contains("linux") || osName.contains("unix"))
                    LINUX
                else
                    UNKNOWN
            }
    }
}
