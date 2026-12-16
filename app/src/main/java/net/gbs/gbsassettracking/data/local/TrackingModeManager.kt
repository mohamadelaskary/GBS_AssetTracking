package net.gbs.gbsassettracking.data.local

import android.content.Context
import androidx.core.content.ContentProviderCompat.requireContext
import net.gbs.gbsassettracking.tools.Tools

object TrackingModeManager {
    public const val ONLINE_MODE = "online"
    public const val OFFLINE_TRACKING_ONLINE_DATABASE = "offline_tracking_online_database"
    public const val OFFLINE_FROM_FILES = "offline_from_files"
    private const val TRACKING_MODE_KEY = "tracking_mode_key"
    fun saveTrackingMode(context: Context, trackingMode: String) {
        Tools.save(context, trackingMode, TRACKING_MODE_KEY)
    }
    fun getTrackingMode(context: Context): String {
        return Tools.get(context, TRACKING_MODE_KEY,ONLINE_MODE)
    }

}