package com.boohat.app

import android.app.Application
import com.boohat.app.data.BooHatDao
import com.boohat.app.data.BooHatDatabase
import com.boohat.app.data.FoodDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class BooHatApp : Application() {

    /** Lives as long as the app process, so writes are not cancelled when a screen closes. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val database: BooHatDatabase by lazy { BooHatDatabase.build(this) }
    val dao: BooHatDao by lazy { database.dao() }
    val foodDao: FoodDao by lazy { database.foodDao() }
    val settings: Settings by lazy { Settings(this) }
    val restTimer: RestTimer by lazy { RestTimer(this, appScope, settings) }

    override fun onCreate() {
        super.onCreate()
        settings // load preferences (e.g. kg or lb) before the first screen draws
    }

    private val writeLock = Mutex()

    /** Runs database writes one at a time, in the order they were requested. */
    fun write(block: suspend BooHatDao.() -> Unit): Job = appScope.launch {
        writeLock.withLock { dao.block() }
    }

    /** [write] for the food diary. */
    fun writeFood(block: suspend FoodDao.() -> Unit): Job = appScope.launch {
        writeLock.withLock { foodDao.block() }
    }

    /** Like [write], but waits and returns the result. Runs in [appScope], so leaving the screen doesn't cancel it. */
    suspend fun <T> writeAndGet(block: suspend BooHatDao.() -> T): T =
        withContext(appScope.coroutineContext) { writeLock.withLock { dao.block() } }
}
