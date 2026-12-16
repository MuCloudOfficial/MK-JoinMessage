package me.mucloud.mcplugin.MK.JoinMessage.internal

import me.mucloud.mcplugin.MK.JoinMessage.Main
import me.mucloud.mcplugin.MK.JoinMessage.group.Group
import me.mucloud.mcplugin.MK.JoinMessage.group.GroupManager
import org.bukkit.Bukkit
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File

object Configuration {

    private lateinit var ConfigFile: File
    private lateinit var Config: YamlConfiguration

    private var checkUpdate: Boolean = true
    private var allowSpy: Boolean = false
    private var GroupSection: List<Group> = GroupManager.POOL()

    internal fun preInit(main: Main){
        if(!main.dataFolder.exists()) main.dataFolder.mkdir()
        ConfigFile = File(main.dataFolder, "config.yml")


        if(!ConfigFile.exists()){
            ConfigFile.parentFile.mkdirs()
            ConfigFile.createNewFile()
            Config = YamlConfiguration.loadConfiguration(ConfigFile).also { it.options().parseComments(true) }.apply{
                set("checkUpdate", checkUpdate)
                set("allowSpy", allowSpy)
                createSection("Groups")
                setComments("checkUpdate",listOf("是否检查更新"))
                setComments("allowSpy", listOf("是否允许可静默进入服务器的用户组"))
                setComments("Groups", listOf("用户组"))
                save(ConfigFile)
            }
        }else{
            Config = YamlConfiguration.loadConfiguration(ConfigFile).also { it.options().parseComments(true) }
        }
    }

    internal fun init(){
        Config.apply { load(ConfigFile)
            checkUpdate = getBoolean("checkUpdate")
            allowSpy = getBoolean("allowSpy")
            // Groups 写成列表（历史文件里是 "Groups: []"）时 getConfigurationSection 拿不到，
            // 这里统一处理掉，避免后面 Group.save 拿不到 section
            val rawGroups = get("Groups")
            if (rawGroups !is org.bukkit.configuration.ConfigurationSection) {
                set("Groups", null)
                createSection("Groups")
            }
            val groupConf = getConfigurationSection("Groups") ?: createSection("Groups")
            groupConf.getValues(false).forEach { (key, _) ->
                val name = key.split(".").last()
                when(name){
                    "DEFAULT" -> {
                        GroupManager.DEFAULT_GROUP().apply {
                            setSound(readSound(key))
                            setJoinMessage(getString("Groups.${key}.JoinMessage") ?: getJoinMessage())
                            setExitMessage(getString("Groups.${key}.ExitMessage") ?: getExitMessage())
                        }
                        insertUser2Group(key, GroupManager.DEFAULT_GROUP())
                    }
                    "SPY" -> insertUser2Group(key, GroupManager.SPY())
                    else -> {
                        if (GroupManager.getGroup(name) != null) return@forEach
                        insertUser2Group(key,
                            Group(
                                name,
                                SOUND = readSound(key),
                                JoinMessage = getString("Groups.${key}.JoinMessage") ?: "§7[§a+§7] {player}",
                                ExitMessage = getString("Groups.${key}.ExitMessage") ?: "§7[§4-§7] {player}"
                            )
                        )
                    }
                }
            }
        }
    }

    private fun readSound(key: String): org.bukkit.Sound {
        val raw = Config.getString("Groups.${key}.sound") ?: Config.getString("Groups.${key}.Sound")
            ?: return org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING
        return try {
            org.bukkit.Sound.valueOf(raw)
        } catch (_: IllegalArgumentException) {
            org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING
        }
    }

    internal fun insertUser2Group(gKey: String, group: Group){
        Config.getStringList("Groups.${gKey}.Members").forEach { m ->
            group.addMember(Bukkit.getOfflinePlayer(m))
        }
    }

    internal fun unInit(){
        save()
    }

    internal fun save() = Config.save(ConfigFile)

    fun Group.save(){
        val path = "Groups.${getName()}"
        val section = Config.getConfigurationSection(path)
            ?: Config.createSection(path)
        section.set("sound", getSound().name)
        section.set("JoinMessage", getJoinMessage())
        section.set("ExitMessage", getExitMessage())
        section.set("Members", getMembers().mapNotNull { Bukkit.getOfflinePlayer(it).name })
    }

}