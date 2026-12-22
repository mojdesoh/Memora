package com.mojdesoh.memora.ui.importflow

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mojdesoh.memora.data.WordSet
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    viewModel: ImportViewModel,
    onDone: (Long) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val existingWordSets by viewModel.existingWordSets.collectAsState()
    var newSetName by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val text = context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).readText()
            } ?: ""
            viewModel.onFileParsed(text)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Import words") }) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!uiState.hasFile) {
                Text(
                    "Pick a .csv, .tsv, or .txt file. Each line should be \"word, translation\" " +
                        "— comma, tab, \"::\", or \" - \" all work as the separator."
                )
                Button(onClick = {
                    filePicker.launch(
                        arrayOf(
                            "text/*",
                            "text/comma-separated-values",
                            "text/csv",
                            "text/tab-separated-values",
                            "text/plain"
                        )
                    )
                }) {
                    Text("Choose file")
                }
            } else {
                val skippedSuffix = if (uiState.skippedLines > 0) {
                    " (skipped ${uiState.skippedLines} unrecognized line(s))"
                } else {
                    ""
                }
                Text("Found ${uiState.parsedPairs.size} words$skippedSuffix")

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(uiState.parsedPairs.take(5)) { (word, translation) ->
                        Text("• $word → $translation", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (uiState.parsedPairs.size > 5) {
                        item {
                            Text(
                                "…and ${uiState.parsedPairs.size - 5} more",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                HorizontalDivider()

                Text("Create a new word set", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = newSetName,
                    onValueChange = { newSetName = it },
                    label = { Text("Word set name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { viewModel.createNewWordSet(newSetName, onDone) },
                        enabled = newSetName.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Create")
                    }
                }

                if (existingWordSets.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Or add to an existing word set", style = MaterialTheme.typography.titleMedium)
                    existingWordSets.forEach { wordSet: WordSet ->
                        OutlinedButton(
                            onClick = { viewModel.addToExistingWordSet(wordSet.id, onDone) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add to \"${wordSet.name}\"")
                        }
                    }
                }
            }
        }
    }
}
