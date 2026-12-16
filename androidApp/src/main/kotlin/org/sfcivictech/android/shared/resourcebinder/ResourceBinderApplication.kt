package org.sfcivictech.android.shared.resourcebinder

import android.app.Application
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.core.context.startKoin
import org.sfcivictech.android.shared.resourcebinder.db.AndroidDriverFactory
import org.sfcivictech.android.shared.resourcebinder.di.sharedModule
import org.sfcivictech.android.shared.resourcebinder.directory.DirectoryBootstrap

class ResourceBinderApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        val koin = startKoin {
            modules(
                sharedModule(AndroidDriverFactory(this@ResourceBinderApplication)) {
                    assets.open("directory-snapshot.json").bufferedReader().use { it.readText() }
                },
            )
        }.koin
        appScope.launch {
            try {
                val state = koin.get<DirectoryBootstrap>().ensureLoaded()
                Log.i(TAG, "Directory ready: version=${state.version}")
            } catch (e: Exception) {
                Log.e(TAG, "Directory bootstrap failed", e)
            }
        }
    }

    private companion object {
        const val TAG = "ResourceBinder"
    }
}
