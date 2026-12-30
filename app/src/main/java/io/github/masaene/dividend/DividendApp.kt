package io.github.masaene.dividend

import android.app.Application
import io.github.masaene.dividend.data.RefreshWorker

class DividendApp : Application() {
    override fun onCreate() {
        super.onCreate()
        RefreshWorker.schedulePeriodic(this)
    }
}
