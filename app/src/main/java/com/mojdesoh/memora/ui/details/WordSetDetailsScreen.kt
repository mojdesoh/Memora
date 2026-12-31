package com.mojdesoh.memora.ui.details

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mojdesoh.memora.data.Card
import com.mojdesoh.memora.data.Rating
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM d, yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordSetDetailsScreen(viewModel: WordSetDetailsViewModel) {
    val wordSet by viewModel.wordSet.collectAsState()
    val cards by viewModel.cards.collectAsState()
    val showFullTable by viewModel.showFullTable.collectAsState()

    val easyCount = cards.count { it.lastRating == Rating.EASY.name }
    val okCount = cards.count { it.lastRating == Rating.OK.name }
    val difficultCount = cards.count { it.lastRating == Rating.DIFFICULT.name }
    val monsterCount = cards.count { it.lastRating == Rating.MONSTER.name }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Library details") }) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(wordSet?.name.orEmpty(), style = MaterialTheme.typography.titleMedium)
            val createdDate = wordSet?.createdAt?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().format(DATE_FORMATTER)
            }
            if (createdDate != null) {
                Text("Created: $createdDate")
            }
            Text("${cards.size} rows")
            Text("Easy: $easyCount")
            Text("Ok: $okCount")
            Text("Difficult: $difficultCount")
            Text("Monster: $monsterCount")

            Button(onClick = { viewModel.toggleFullTable() }) {
                Text(if (showFullTable) "See less" else "See more")
            }

            if (showFullTable) {
                HorizontalDivider()
                WordTableHeader()
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(cards, key = { it.id }) { card ->
                        WordTableRow(card)
                    }
                }
            }
        }
    }
}

@Composable
private fun WordTableHeader() {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text("Word", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
        Text("Meaning", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
        Text("Status", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.7f))
    }
}

@Composable
private fun WordTableRow(card: Card) {
    val status = card.lastRating?.let { ratingName ->
        runCatching { Rating.valueOf(ratingName).label }.getOrDefault(ratingName)
    } ?: "New"

    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(card.word, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Text(card.translation, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Text(status, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.7f))
    }
}
