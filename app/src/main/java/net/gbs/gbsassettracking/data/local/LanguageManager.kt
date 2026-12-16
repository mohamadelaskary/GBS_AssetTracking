package net.gbs.gbsassettracking.data.local

import android.content.Context
import android.view.View
import net.gbs.gbsassettracking.tools.Tools
import java.util.Locale

object LanguageManager {
    public const val ARABIC_KEY = "ar"
    public const val ENGLISH_KEY = "en"

    private const val LANGUAGE_KEY = "language_key"

    fun saveLanguage(context: Context, lang: String) {
        Tools.save(context, lang, LANGUAGE_KEY)
    }
    fun getLanguage(context: Context): String {
        return Tools.get(context, LANGUAGE_KEY,ENGLISH_KEY)
    }
    fun applyLanguage(context: Context) {
        val lang = getLanguage(context)
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = context.resources.configuration
        config.setLocale(locale)

        context.resources.updateConfiguration(
            config,
            context.resources.displayMetrics
        )
    }
}