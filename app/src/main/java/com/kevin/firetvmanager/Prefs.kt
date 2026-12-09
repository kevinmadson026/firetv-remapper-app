package com.kevin.firetvmanager

import android.content.Context
import android.content.SharedPreferences

/**
 * Persistent configuration: Fire TV address and the four app packages the
 * remapper script swaps the remote's shortcut buttons to, plus the Live TV
 * package/target, language preference, and theme mode preference.
 */
class Prefs(context: Context) {

    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("firetv_remapper_prefs", Context.MODE_PRIVATE)

    var ip: String
        get() = sp.getString(KEY_IP, "") ?: ""
        set(value) = sp.edit().putString(KEY_IP, value).apply()

    var port: Int
        get() = sp.getInt(KEY_PORT, 5555)
        set(value) = sp.edit().putInt(KEY_PORT, value).apply()

    var app1Package: String
        get() = sp.getString(KEY_APP1, "org.smarttube.stable") ?: ""
        set(value) = sp.edit().putString(KEY_APP1, value).apply()

    var app1Code: String
        get() = sp.getString(KEY_APP1_CODE, "02e9") ?: "02e9"
        set(value) = sp.edit().putString(KEY_APP1_CODE, value).apply()

    var app2Package: String
        get() = sp.getString(KEY_APP2, "com.colinet.boxv3") ?: ""
        set(value) = sp.edit().putString(KEY_APP2, value).apply()

    var app2Code: String
        get() = sp.getString(KEY_APP2_CODE, "02e8") ?: "02e8"
        set(value) = sp.edit().putString(KEY_APP2_CODE, value).apply()

    var app3Package: String
        get() = sp.getString(KEY_APP3, "com.instantbits.cast.receiver") ?: ""
        set(value) = sp.edit().putString(KEY_APP3, value).apply()

    var app3Code: String
        get() = sp.getString(KEY_APP3_CODE, "02ea") ?: "02ea"
        set(value) = sp.edit().putString(KEY_APP3_CODE, value).apply()

    var app4Package: String
        get() = sp.getString(KEY_APP4, "de.belu.appstarter") ?: ""
        set(value) = sp.edit().putString(KEY_APP4, value).apply()

    var app4Code: String
        get() = sp.getString(KEY_APP4_CODE, "02eb") ?: "02eb"
        set(value) = sp.edit().putString(KEY_APP4_CODE, value).apply()

    var liveTvPackage: String
        get() = sp.getString(KEY_LIVETV_PKG, "com.amazon.tv.livetv") ?: ""
        set(value) = sp.edit().putString(KEY_LIVETV_PKG, value).apply()

    var liveTvTarget: String
        get() = sp.getString(KEY_LIVETV_TARGET, "com.amazon.tv.launcher/.deeplink.activity.RecentDeepLinkActivityDI") ?: ""
        set(value) = sp.edit().putString(KEY_LIVETV_TARGET, value).apply()

    var language: String
        get() = sp.getString(KEY_LANGUAGE, "pt-BR") ?: "pt-BR"
        set(value) = sp.edit().putString(KEY_LANGUAGE, value).apply()

    var isDarkMode: Boolean
        get() = sp.getBoolean(KEY_DARK_MODE, false)
        set(value) = sp.edit().putBoolean(KEY_DARK_MODE, value).apply()

    companion object {
        private const val KEY_IP = "ip"
        private const val KEY_PORT = "port"
        private const val KEY_APP1 = "app1_package"
        private const val KEY_APP1_CODE = "app1_code"
        private const val KEY_APP2 = "app2_package"
        private const val KEY_APP2_CODE = "app2_code"
        private const val KEY_APP3 = "app3_package"
        private const val KEY_APP3_CODE = "app3_code"
        private const val KEY_APP4 = "app4_package"
        private const val KEY_APP4_CODE = "app4_code"
        private const val KEY_LIVETV_PKG = "livetv_package"
        private const val KEY_LIVETV_TARGET = "livetv_target"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_DARK_MODE = "dark_mode"
    }
}
