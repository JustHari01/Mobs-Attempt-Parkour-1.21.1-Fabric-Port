package net.barribob.parkour.config

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonWriter
import net.barribob.parkour.Parkour
import java.io.File
import java.lang.reflect.Type
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.StandardCopyOption

data class Config<T>(val data: T, val configVersion: String)

class ConfigManager {
    fun <T> handleConfigLoad(defaultConfig: Config<T>, typeToken: TypeToken<Config<T>>, modid: String): T {
        val directory = File("./config/$modid/")
        val configFile = File(directory, "config.json")
        val gson = Gson()
        val configType: Type = typeToken.type

        try {
            Files.createDirectories(directory.toPath())

            if (configFile.exists()) {
                val existingConfig: Config<T>? = Files.newBufferedReader(configFile.toPath(), StandardCharsets.UTF_8).use { reader ->
                    gson.fromJson(reader, configType)
                }

                if (existingConfig != null) {
                    try {
                        if (compareVersions(defaultConfig.configVersion, existingConfig.configVersion) <= 0) {
                            return existingConfig.data
                        }

                        val configBackup = File(directory, "config_${existingConfig.configVersion}.json")
                        Files.copy(configFile.toPath(), configBackup.toPath(), StandardCopyOption.REPLACE_EXISTING)
                        Parkour.logger.warn(
                            "Config file for {} is outdated. Created backup of config ({}), and using new defaults.",
                            modid,
                            configBackup.name
                        )
                    } catch (exception: IllegalArgumentException) {
                        Parkour.logger.error("Failed to read config file for {}: invalid config version.", modid, exception)
                        return defaultConfig.data
                    }
                }
            }

            Files.newBufferedWriter(configFile.toPath(), StandardCharsets.UTF_8).use { writer ->
                JsonWriter(writer).use { jsonWriter ->
                    jsonWriter.setIndent("\t")
                    gson.toJson(defaultConfig, configType, jsonWriter)
                }
            }
        } catch (exception: Exception) {
            Parkour.logger.error("Failed to read or write config file for {}.", modid, exception)
            return defaultConfig.data
        }

        return defaultConfig.data
    }

    private fun compareVersions(left: String?, right: String?): Int {
        val versionPattern = Regex("^[0-9]+(\\.[0-9]+)*$")
        require(left != null && versionPattern.matches(left)) { "Invalid version format" }
        require(right != null && versionPattern.matches(right)) { "Invalid version format" }

        val leftParts = left.split('.').map(String::toInt)
        val rightParts = right.split('.').map(String::toInt)
        val partCount = maxOf(leftParts.size, rightParts.size)

        for (index in 0 until partCount) {
            val comparison = (leftParts.getOrElse(index) { 0 }).compareTo(rightParts.getOrElse(index) { 0 })
            if (comparison != 0) return comparison
        }
        return 0
    }
}
