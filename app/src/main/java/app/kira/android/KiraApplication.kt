package app.kira.android

import android.app.Application
import app.kira.android.di.AppContainer
import app.kira.android.di.DefaultAppContainer
import app.kira.core.data.KiraDataLayer
import app.kira.core.data.create

/** Owns the single application container for the whole process (ADR-011). */
class KiraApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(KiraDataLayer.create(this))
    }
}
