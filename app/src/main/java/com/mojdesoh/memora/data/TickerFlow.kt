package com.mojdesoh.memora.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Emits immediately, then every [periodMillis]. Used to re-run "due now" queries against the
 * real wall clock, since a Room Flow only re-emits when the underlying table changes — not when
 * a card's nextReviewAt simply passes while nothing else is written.
 */
fun tickerFlow(periodMillis: Long): Flow<Unit> = flow {
    while (true) {
        emit(Unit)
        delay(periodMillis)
    }
}
