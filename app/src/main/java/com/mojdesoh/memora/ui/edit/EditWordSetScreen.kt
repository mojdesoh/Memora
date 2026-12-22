package com.mojdesoh.memora.ui.edit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWordSetScreen(
    viewModel: EditWordSetViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var nameField by remember { mutableStateOf("") }
    var nameInitialized by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.name) {
        if (!nameInitialized && uiState.name.isNotEmpty()) {
            nameField = uiState.name
            nameInitialized = true
        }
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val text = context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).readText()
            } ?: ""
            viewModel.onFileParsed(text)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Edit library") }) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Rename", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = nameField,
                onValueChange = { nameField = it },
                label = { Text("Library name") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { viewModel.rename(nameField) },
                enabled = nameField.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save name")
            }

            HorizontalDivider()

            Text("Add a new list", style = MaterialTheme.typography.titleMedium)
            Text(
                "The imported rows are merged into this library — once added, they can't be " +
                    "split back out. New rows are appended after the existing ones."
            )

            if (!uiState.hasFile) {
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

                Button(
                    onClick = { viewModel.addParsedWords() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add ${uiState.parsedPairs.size} words to this library")
                }
            }

            HorizontalDivider()

            Button(
                onClick = { showDeleteConfirm = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete library")
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete \"${uiState.name}\"?") },
            text = { Text("Are you sure? This removes the library and all its words. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.delete(onDone = onBack)
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
