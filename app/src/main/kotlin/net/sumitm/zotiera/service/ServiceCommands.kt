package net.sumitm.zotiera.service

import android.content.Context
import android.content.Intent

/**
 * 服务的命令入口。
 *
 * 命令必须能在服务没起来时生效（磁贴、页面里加网络），所以走 `startService` + action 而不是 Flow。
 */
object ServiceCommands {
    const val ACTION_START = "net.sumitm.zotiera.action.START"
    const val ACTION_START_AT_BOOT = "net.sumitm.zotiera.action.START_AT_BOOT"
    const val ACTION_STOP = "net.sumitm.zotiera.action.STOP"
    const val ACTION_SYNC_MEMBERSHIP = "net.sumitm.zotiera.action.SYNC_MEMBERSHIP"
    const val ACTION_RECONFIGURE = "net.sumitm.zotiera.action.RECONFIGURE"
    const val ACTION_ORBIT = "net.sumitm.zotiera.action.ORBIT"
    const val ACTION_DEORBIT = "net.sumitm.zotiera.action.DEORBIT"

    const val EXTRA_WORLD_ID = "world_id"
    const val EXTRA_SEED = "seed"

    @JvmStatic
    fun start(context: Context) = send(context, ACTION_START)

    fun startAtBoot(context: Context) = send(context, ACTION_START_AT_BOOT)

    @JvmStatic
    fun stop(context: Context) = send(context, ACTION_STOP)

    fun syncMembership(context: Context) = send(context, ACTION_SYNC_MEMBERSHIP)

    /** 隧道配置变了（全隧道开关、DNS 模式），按当前网络集合重建。 */
    @JvmStatic
    fun reconfigure(context: Context) = send(context, ACTION_RECONFIGURE)

    @JvmStatic
    fun orbit(context: Context, worldId: Long, seed: Long) = send(context, ACTION_ORBIT) {
        it.putExtra(EXTRA_WORLD_ID, worldId).putExtra(EXTRA_SEED, seed)
    }

    @JvmStatic
    fun deorbit(context: Context, worldId: Long, seed: Long) = send(context, ACTION_DEORBIT) {
        it.putExtra(EXTRA_WORLD_ID, worldId).putExtra(EXTRA_SEED, seed)
    }

    private fun send(context: Context, action: String, fill: (Intent) -> Unit = {}) {
        val intent = Intent(context, ZeroTierOneService::class.java).setAction(action)
        fill(intent)
        context.startService(intent)
    }
}
