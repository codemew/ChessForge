package com.chessforge.update

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class) // For Android's JSON reader.
class ReleaseTest {
    private val home = "https://github.com/codemew/ChessForge"

    private fun asset(name: String, version: String = "0.3.0", more: String = "") =
        """{"name":"$name","state":"uploaded","size":1000,"browser_download_url":"$home/releases/download/v$version/$name"$more}"""

    private fun read(json: String, abis: List<String> = listOf("arm64-v8a", "armeabi-v7a")) = readReleases(json, abis, home)

    @Test
    fun `the file for this processor is chosen`() {
        val files = asset("ChessForge-0.3.0-x86_64.apk") + "," + asset("ChessForge-0.3.0-arm64-v8a.apk", more = ""","digest":"sha256:ABCD"""")
        val json = """[{"tag_name":"v0.3.0","draft":false,"prerelease":true,"assets":[$files]}]"""
        assertThat(read(json)).containsExactly(
            Release(Version(0, 3, 0), "$home/releases/tag/v0.3.0", "$home/releases/download/v0.3.0/ChessForge-0.3.0-arm64-v8a.apk", 1000, "abcd"),
        )
        assertThat(read(json, listOf("x86_64", "arm64-v8a")).single().file).endsWith("x86_64.apk")
    }

    @Test
    fun `what is not a complete release of ours is passed over`() {
        val good = asset("ChessForge-0.3.0-arm64-v8a.apk")
        val elsewhere = good.replace(home, "https://github.com/someone/else")
        val json = """[
            {"tag_name":"v0.9.0","draft":true,"assets":[$good]},
            {"tag_name":"nightly","assets":[$good]},
            {"tag_name":"v0.8.0","assets":[]},
            {"tag_name":"v0.7.0"},
            {"tag_name":"v0.6.0","assets":[$elsewhere]},
            {"tag_name":"v0.5.0","assets":[${good.replace("uploaded", "starter")}]},
            {"tag_name":"v0.4.0","assets":[${good.replace("1000", "0")}]},
            {"tag_name":"v0.3.0","assets":[$good]}
        ]"""
        assertThat(read(json).map { it.version }).containsExactly(Version(0, 3, 0))
        assertThat(read(json).single().sha256).isNull()
    }

    @Test
    fun `versions are ordered by number, not by letter`() {
        assertThat(Version.parse("v0.10.0")!!).isGreaterThan(Version.parse("0.9.12")!!)
        assertThat(Version.parse("1.0.0")!!).isGreaterThan(Version.parse("v0.99.99")!!)
        for (text in listOf("", "v1.2", "1.2.3-beta", "v1.2.3.4", "one")) assertThat(Version.parse(text)).isNull()
    }

    @Test
    fun `a release survives being written down`() {
        for (hash in listOf("abcd", null)) {
            val release = Release(Version(1, 2, 3), "$home/x", "$home/y.apk", 5_000_000_000, hash)
            assertThat(Release.fromJson(release.toJson())).isEqualTo(release)
        }
    }
}
