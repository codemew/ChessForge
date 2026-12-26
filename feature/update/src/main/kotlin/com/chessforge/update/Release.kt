package com.chessforge.update

import org.json.JSONArray
import org.json.JSONObject

/** The version in a release's name, such as `v0.3.0`. */
data class Version(val major: Int, val minor: Int, val patch: Int) : Comparable<Version> {
    override fun compareTo(other: Version) = compareValuesBy(this, other, Version::major, Version::minor, Version::patch)
    override fun toString() = "$major.$minor.$patch"

    companion object {
        private val Form = Regex("""v?(\d{1,4})\.(\d{1,2})\.(\d{1,2})""")

        fun parse(text: String): Version? =
            Form.matchEntire(text)?.destructured?.let { (major, minor, patch) -> Version(major.toInt(), minor.toInt(), patch.toInt()) }
    }
}

/** A published version and the file of it that fits this device. */
data class Release(
    val version: Version,
    /** Where a person can read about it. */
    val page: String,
    val file: String,
    val size: Long,
    /** In hexadecimal. Null if the server does not say. */
    val sha256: String?,
) {
    fun toJson(): String =
        JSONObject(mapOf("version" to "$version", "page" to page, "file" to file, "size" to size, "sha256" to sha256)).toString()

    companion object {
        fun fromJson(text: String): Release = JSONObject(text).run {
            Release(checkNotNull(Version.parse(getString("version"))), getString("page"), getString("file"), getLong("size"), textOrNull("sha256"))
        }
    }
}

/**
 * Reads GitHub's list of releases. Whatever is not a complete release of ours is passed over, so that a draft, a
 * release for something else or a missing file never stops the search. [abis] are this device's processor types, best
 * first. Files outside [home], the repository's own page, are not taken.
 */
internal fun readReleases(json: String, abis: List<String>, home: String): List<Release> = JSONArray(json).objects().mapNotNull { entry ->
    val version = Version.parse(entry.optString("tag_name"))
    if (version == null || entry.optBoolean("draft")) return@mapNotNull null
    val files = entry.optJSONArray("assets")?.objects().orEmpty().filter {
        it.optString("state", "uploaded") == "uploaded" && it.optString("browser_download_url").startsWith("$home/releases/download/")
    }
    val file = abis.firstNotNullOfOrNull { abi -> files.firstOrNull { it.optString("name").endsWith("-$abi.apk") } } ?: return@mapNotNull null
    Release(
        version,
        page = "$home/releases/tag/${entry.getString("tag_name")}",
        file = file.getString("browser_download_url"),
        size = file.optLong("size").takeIf { it > 0 } ?: return@mapNotNull null,
        sha256 = file.textOrNull("digest")?.takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:")?.lowercase(),
    )
}

private fun JSONArray.objects() = (0 until length()).mapNotNull(::optJSONObject)
private fun JSONObject.textOrNull(name: String) = if (isNull(name)) null else optString(name)
