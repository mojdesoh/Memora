package com.mojdesoh.memora.ui.study

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mojdesoh.memora.data.Rating

private const val NOTE_MAX_LENGTH = 100

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(viewModel: StudyViewModel, onHome: () -> Unit) {
    val currentCard by viewModel.currentCard.collectAsState()
    val isFlipped by viewModel.isFlipped.collectAsState()
    val hasRevealed by viewModel.hasRevealed.collectAsState()
    val reviewedCount by viewModel.reviewedCount.collectAsState()
    val batchComplete by viewModel.batchComplete.collectAsState()
    val batchSummary by viewModel.batchSummary.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Study") }) }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center
        ) {
            if (batchComplete) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Congratulations! 🎉", style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Easy: ${batchSummary.easy}")
                    Text("Ok: ${batchSummary.ok}")
                    Text("Difficult: ${batchSummary.difficult}")
                    Text("Monster: ${batchSummary.monster}")
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onHome) {
                            Text("Home")
                        }
                        Button(onClick = { viewModel.continueBatch() }) {
                            Text("Continue")
                        }
                    }
                }
            } else if (currentCard == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Nothing due right now", style = MaterialTheme.typography.headlineSmall)
                    if (reviewedCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Reviewed $reviewedCount card(s) this session")
                    }
                }
            } else {
                val card = requireNotNull(currentCard)
                var noteText by remember(card.id) { mutableStateOf(card.note ?: "") }
                val rotation by animateFloatAsState(
                    targetValue = if (isFlipped) 180f else 0f,
                    animationSpec = tween(durationMillis = 400),
                    label = "cardFlip"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .align(Alignment.TopCenter),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 220.dp)
                            .graphicsLayer {
                                rotationY = rotation
                                cameraDistance = 12f * density
                            }
                            .clickable { viewModel.flip() }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                                .graphicsLayer {
                                    // Counter-rotate the content past the midpoint so the
                                    // revealed side reads normally instead of mirrored.
                                    rotationY = if (rotation > 90f) 180f else 0f
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (rotation <= 90f) {
                                Text(
                                    text = card.word,
                                    style = MaterialTheme.typography.headlineMedium,
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = card.translation,
                                        style = MaterialTheme.typography.headlineSmall,
                                        textAlign = TextAlign.Center
                                    )
                                    if (!card.sampleSentence.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = card.sampleSentence,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontStyle = FontStyle.Italic
                                            ),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (!card.note.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = card.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (hasRevealed) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RatingButton(
                                rating = Rating.EASY,
                                intervalLabel = easyIntervalLabel(card.easyStreak),
                                modifier = Modifier.weight(1f)
                            ) { viewModel.rate(card, it, noteText.trim().ifBlank { null }) }
                            RatingButton(
                                rating = Rating.OK,
                                intervalLabel = formatInterval(Rating.OK),
                                modifier = Modifier.weight(1f)
                            ) { viewModel.rate(card, it, noteText.trim().ifBlank { null }) }
                            RatingButton(
                                rating = Rating.DIFFICULT,
                                intervalLabel = formatInterval(Rating.DIFFICULT),
                                modifier = Modifier.weight(1f)
                            ) { viewModel.rate(card, it, noteText.trim().ifBlank { null }) }
                            RatingButton(
                                rating = Rating.MONSTER,
                                intervalLabel = formatInterval(Rating.MONSTER),
                                modifier = Modifier.weight(1f)
                            ) { viewModel.rate(card, it, noteText.trim().ifBlank { null }) }
                        }

                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { if (it.length <= NOTE_MAX_LENGTH) noteText = it },
                            label = { Text("Note (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingButton(
    rating: Rating,
    intervalLabel: String,
    modifier: Modifier,
    onClick: (Rating) -> Unit
) {
    OutlinedButton(
        onClick = { onClick(rating) },
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                rating.label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false
            )
            Text(intervalLabel, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun formatInterval(rating: Rating): String {
    val minutes = rating.interval.toMinutes()
    return if (minutes >= 1440) "${minutes / 1440}d" else "${minutes}m"
}

private fun easyIntervalLabel(easyStreak: Int): String = when (easyStreak) {
    0 -> "4d"
    1 -> "8d"
    else -> "Done"
}
