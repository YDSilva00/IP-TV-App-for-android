package com.pulsetv.app

import android.app.Application
import android.content.Context
import android.content.Intent
import com.pulsetv.app.data.Channel
import com.pulsetv.app.data.ChannelRepository
import com.pulsetv.app.data.UserPrefs
import com.pulsetv.app.player.PlayerActivity

class PulseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
    }
}

/** Tiny manual service locator — avoids a DI framework for an app this size. */
object AppGraph {
    lateinit var prefs: UserPrefs
        private set
    lateinit var repo: ChannelRepository
        private set

    /** Channels the player can zap through (the list the user started from). */
    var queue: List<Channel> = emptyList()
    var queueIndex: Int = 0

    fun init(context: Context) {
        prefs = UserPrefs(context)
        repo = ChannelRepository(context, prefs)
    }

    fun play(context: Context, channel: Channel, list: List<Channel>) {
        val q = list.ifEmpty { listOf(channel) }
        queue = q
        queueIndex = q.indexOf(channel).coerceAtLeast(0)
        if (q.getOrNull(queueIndex) != channel) {
            queue = listOf(channel) + q
            queueIndex = 0
        }
        context.startActivity(Intent(context, PlayerActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK.takeIf { context !is android.app.Activity } ?: 0))
    }
}
