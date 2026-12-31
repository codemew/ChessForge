package com.chessforge.app

import android.app.Application
import android.app.LocaleManager
import android.os.LocaleList
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The app is in English on every phone, so its numbers and dates have to be as well. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class EnglishTest {

    private val application = ApplicationProvider.getApplicationContext<Application>()
    private val manager = application.getSystemService(LocaleManager::class.java)

    private fun english(device: String) = Languages.english(LocaleList.forLanguageTags(device))?.toLanguageTags()

    @Test
    fun `a phone that speaks English is left alone, and any other gets the English its owner knows`() {
        assertThat(english("en-IN,bn-IN")).isNull()
        assertThat(english("bn-IN,en-IN")).isEqualTo("en-IN")
        assertThat(english("fr-FR")).isEqualTo("en-GB")
    }

    @Test
    fun `whoever had chosen Bengali gets English`() {
        manager.applicationLocales = LocaleList.forLanguageTags("bn")
        Languages.tell(manager, LocaleList.forLanguageTags("en-IN"))
        assertThat(manager.applicationLocales.isEmpty).isTrue()
    }

    @Test
    fun `Android is told to use English on a phone in another language`() {
        Languages.tell(manager, LocaleList.forLanguageTags("bn-BD,en-GB"))
        assertThat(manager.applicationLocales.toLanguageTags()).isEqualTo("en-GB")
    }
}
