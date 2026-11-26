package net.barribob.parkour

import com.google.gson.reflect.TypeToken
import net.barribob.parkour.ai.AIInjector
import net.barribob.parkour.ai.JumpToTargetGoal
import net.barribob.parkour.config.Config
import net.barribob.parkour.config.ConfigManager
import net.barribob.parkour.runtime.ServerActionScheduler
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.minecraft.entity.EntityType
import org.slf4j.LoggerFactory

data class AiInfo(val priority: Int = 0, val mobId: String)

object Parkour {
    const val MODID = "mobs_attempt_parkour"

    // Keep the config schema version unchanged so existing per-mob settings survive this port.
    const val CONFIG_VERSION = "0.2.1"

    val logger = LoggerFactory.getLogger(MODID)
    val aiInjector = AIInjector()
    val serverEventScheduler = ServerActionScheduler()
    val configManager = ConfigManager()
}

@Suppress("unused")
fun init() {
    val defaultMobs = listOf(
        Pair(1, EntityType.ZOMBIE),
        Pair(1, EntityType.ZOMBIE_VILLAGER),
        Pair(1, EntityType.ZOMBIFIED_PIGLIN),
        Pair(1, EntityType.SILVERFISH),
        Pair(1, EntityType.ENDERMITE),
        Pair(1, EntityType.ENDERMAN),
        Pair(1, EntityType.WITHER_SKELETON),
        Pair(1, EntityType.SKELETON),
        Pair(2, EntityType.SPIDER),
        Pair(2, EntityType.CAVE_SPIDER),
        Pair(1, EntityType.PILLAGER),
        Pair(1, EntityType.VINDICATOR),
        Pair(3, EntityType.ILLUSIONER),
        Pair(2, EntityType.WITCH),
        Pair(0, EntityType.IRON_GOLEM),
        Pair(3, EntityType.CREEPER)
    ).map { AiInfo(it.first, EntityType.getId(it.second).toString()) }

    val configType = object : TypeToken<Config<List<AiInfo>>>() {}
    val defaultConfig = Config(defaultMobs, Parkour.CONFIG_VERSION)
    val configData = Parkour.configManager.handleConfigLoad(defaultConfig, configType, Parkour.MODID)

    configData.forEach { mob ->
        Parkour.aiInjector.addGoalInjection(mob.mobId) { entity ->
            Pair(mob.priority, JumpToTargetGoal(entity))
        }
    }

    ServerTickEvents.START_SERVER_TICK.register { _ ->
        Parkour.serverEventScheduler.updateEvents()
    }
}
