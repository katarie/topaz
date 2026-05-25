package com.dualframe.pro

import android.app.Application
import com.dualframe.pro.core.billing.BillingManager
import com.dualframe.pro.core.billing.ProStatusManager
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class DualFrameApplication : Application() {

    @Inject lateinit var billingManager: BillingManager
    @Inject lateinit var proStatusManager: ProStatusManager

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        billingManager.connect {
            proStatusManager.startTracking()
        }
    }

    override fun onTerminate() {
        billingManager.release()
        super.onTerminate()
    }
}
