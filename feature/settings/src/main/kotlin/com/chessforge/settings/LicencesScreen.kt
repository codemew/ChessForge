package com.chessforge.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.design.ForgeIconButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.chessforge.design.R as DesignR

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
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                ForgeIconButton(DesignR.drawable.ic_arrow_back, stringResource(R.string.settings_back), onLeave)
                Text(
                    stringResource(R.string.settings_licences),
                    Modifier.padding(start = 4.dp).semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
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
