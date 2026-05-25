package com.dualframe.pro.core.storage

import android.content.Context
import android.os.Environment
import android.os.StatFs
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaStoreManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun getAvailableStorageBytes(): Long {
        return try {
            val stat = StatFs(Environment.getExternalStorageDirectory().path)
            stat.availableBlocksLong * stat.blockSizeLong
        } catch (e: Exception) {
            Timber.e(e, "Failed to get storage info")
            Long.MAX_VALUE
        }
    }

    fun isStorageSufficient(): Boolean = getAvailableStorageBytes() > LOW_STORAGE_THRESHOLD_BYTES
    fun isStorageCritical(): Boolean = getAvailableStorageBytes() < CRITICAL_STORAGE_BYTES

    companion object {
        const val LOW_STORAGE_THRESHOLD_BYTES = 500 * 1024 * 1024L // 500 MB
        const val CRITICAL_STORAGE_BYTES = 100 * 1024 * 1024L // 100 MB
    }
}
