package com.kevin.firetvmanager

import android.content.Context
import java.io.File

/**
 * Keeps one local copy of firetv-remapper.sh in the app's private storage
 * (editable in the Editor tab), seeded the first time from the bundled
 * asset (the known-good version worked out in testing).
 */
object ScriptStore {

    private const val ASSET_NAME = "firetv-remapper-default.sh"
    private const val LOCAL_NAME = "firetv-remapper.sh"

    data class ScriptPackages(
        val app1Package: String? = null,
        val app2Package: String? = null,
        val app3Package: String? = null,
        val app4Package: String? = null,
        val liveTvPackage: String? = null,
        val liveTvTarget: String? = null,
        val app1Code: String? = null,
        val app2Code: String? = null,
        val app3Code: String? = null,
        val app4Code: String? = null
    )

    fun localFile(context: Context): File = File(context.filesDir, LOCAL_NAME)

    fun readDefault(context: Context): String =
        context.assets.open(ASSET_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }

    /** Reads the local copy, seeding it from the bundled default on first use. */
    fun readLocal(context: Context): String {
        val file = localFile(context)
        if (!file.exists()) {
            file.writeText(readDefault(context), Charsets.UTF_8)
        }
        return file.readText(Charsets.UTF_8)
    }

    fun writeLocal(context: Context, content: String) {
        localFile(context).writeText(content, Charsets.UTF_8)
    }

    /**
     * Parses APP01..APP04, LIVETV_PACKAGE/LIVETV_TARGET and TARGET_EVENT_*
     * assignments from [script].
     */
    fun parsePackages(script: String): ScriptPackages {
        return ScriptPackages(
            app1Package = getAssignment(script, "APP01_PACKAGE"),
            app2Package = getAssignment(script, "APP02_PACKAGE"),
            app3Package = getAssignment(script, "APP03_PACKAGE"),
            app4Package = getAssignment(script, "APP04_PACKAGE"),
            liveTvPackage = getAssignment(script, "LIVETV_PACKAGE"),
            liveTvTarget = getAssignment(script, "LIVETV_TARGET"),
            app1Code = getAssignment(script, "TARGET_EVENT_PRIMEVIDEO"),
            app2Code = getAssignment(script, "TARGET_EVENT_NETFLIX"),
            app3Code = getAssignment(script, "TARGET_EVENT_DISNEY"),
            app4Code = getAssignment(script, "TARGET_EVENT_HULU")
        )
    }

    private fun getAssignment(script: String, name: String): String? {
        val regex = Regex("(?m)^\\s*${Regex.escape(name)}=\"([^\"]*)\"")
        return regex.find(script)?.groupValues?.getOrNull(1)
    }

    /**
     * Replaces the APP01..APP04/LIVETV_PACKAGE/LIVETV_TARGET assignment lines
     * in [script] with the values from [prefs]. Only lines that still match
     * the expected `NAME="..."` shape (optionally preceded by a comment) are
     * touched, so the rest of the script is left exactly as-is.
     */
    fun applyPackages(script: String, prefs: Prefs): String {
        var result = script
        result = setAssignment(result, "APP01_PACKAGE", prefs.app1Package)
        result = setAssignment(result, "APP02_PACKAGE", prefs.app2Package)
        result = setAssignment(result, "APP03_PACKAGE", prefs.app3Package)
        result = setAssignment(result, "APP04_PACKAGE", prefs.app4Package)
        result = setAssignment(result, "LIVETV_PACKAGE", prefs.liveTvPackage)
        result = setAssignment(result, "LIVETV_TARGET", prefs.liveTvTarget)
        result = setAssignment(result, "TARGET_EVENT_PRIMEVIDEO", prefs.app1Code)
        result = setAssignment(result, "TARGET_EVENT_NETFLIX", prefs.app2Code)
        result = setAssignment(result, "TARGET_EVENT_DISNEY", prefs.app3Code)
        result = setAssignment(result, "TARGET_EVENT_HULU", prefs.app4Code)
        return result
    }

    private fun setAssignment(script: String, name: String, value: String): String {
        if (value.isEmpty()) return script
        // Matches lines like: NAME="old value"   # comment
        // but not a commented-out line (starting with #).
        val regex = Regex("(?m)^${Regex.escape(name)}=\"[^\"]*\"")
        if (!regex.containsMatchIn(script)) return script
        var first = true
        return regex.replace(script) { match ->
            if (first) {
                first = false
                "$name=\"$value\""
            } else {
                match.value
            }
        }
    }
}
