package me.mucloud.mcplugin.MK.JoinMessage.group

import me.mucloud.mcplugin.MK.JoinMessage.internal.SendMode
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.Sound
import java.util.UUID

class Group(
    private var Name: String,
    private var Mode: SendMode = SendMode.CHAT,
    private var SOUND: Sound = Sound.BLOCK_NOTE_BLOCK_PLING,
    private var JoinMessage: String = "§7[§a+§7] {player}",
    private var ExitMessage: String = "§7[§4-§7] {player}",
    private val Member: MutableSet<UUID> = linkedSetOf()
): Iterable<OfflinePlayer>{

    fun getName(): String = Name
    fun getJoinMessage(): String = JoinMessage
    fun getExitMessage(): String = ExitMessage
    fun getMode(): SendMode = Mode
    fun getSound(): Sound = SOUND

    fun setJoinMessage(msg: String){
        JoinMessage = msg
    }

    fun setExitMessage(msg: String){
        ExitMessage = msg
    }

    fun setSound(sound: Sound){
        SOUND = sound
    }

    fun addMember(player: OfflinePlayer): Boolean = Member.add(player.uniqueId)

    fun delMember(player: OfflinePlayer): Boolean = Member.remove(player.uniqueId)

    fun getMembers(): Set<UUID> = Member

    fun info(): String {
        val res = StringBuilder()
        res.append("| 组名: $Name\n")
        res.append("| 该组的声音: ${SOUND.name}\n")
        res.append("| 进服消息: $JoinMessage\n")
        res.append("| 退服消息: $ExitMessage\n")
        res.append("| 该组当前成员(${Member.size}):\n| ")
        res.append(Member.mapNotNull { Bukkit.getOfflinePlayer(it).name }.joinToString(", "))
        return res.toString()
    }

    fun equalsName(name: String): Boolean{
        return name == Name
    }

    fun contains(player: OfflinePlayer): Boolean = Member.contains(player.uniqueId)

    fun size(): Int = Member.size
    override fun iterator(): Iterator<OfflinePlayer> = Member.map { Bukkit.getOfflinePlayer(it) }.iterator()

}