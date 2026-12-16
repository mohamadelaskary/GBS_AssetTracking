package net.gbs.gbsassettracking

import android.app.Application
import android.content.Context
import dagger.hilt.android.HiltAndroidApp
import net.gbs.gbsassettracking.data.local.LanguageManager

@HiltAndroidApp
class MyApp: Application() {

    override fun attachBaseContext(base: Context) {
        LanguageManager.applyLanguage(base)
        super.attachBaseContext(base)
    }
}