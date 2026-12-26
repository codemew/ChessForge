package com.chessforge.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chessforge.design.ForgeBackground
import com.chessforge.design.ScreenHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The notices and licence texts packaged in `assets/licenses`, notices first. */
@Composable
fun LicencesScreen(onLeave: () -> Unit, modifier: Modifier = Modifier) {
    val assets = LocalContext.current.assets
    val paragraphs by produceState(emptyList<String>()) {
        value = withContext(Dispatchers.IO) {
            listOf("licenses/notices.txt", "licenses/stockfish-gpl-3.0.txt", "licenses/stockfish-authors.txt").flatMap { path ->
                assets.open(path).bufferedReader().use { it.readText() }.split(Regex("\n\\s*\n")).filter(String::isNotBlank)
            }
        }
    }
    ForgeBackground(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            ScreenHeader(null, stringResource(R.string.settings_licences), onBack = onLeave, backLabel = stringResource(R.string.settings_back)) {
                // As wide as the way back, so that the title is in the middle.
                Spacer(Modifier.size(48.dp))
            }
            LazyColumn(
                Modifier.align(Alignment.CenterHorizontally).widthIn(max = 720.dp),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(paragraphs) { Text(it.trimEnd(), style = MaterialTheme.typography.bodyMedium) }
            }
        }
    }
}
