package com.garsontech.fluxlist.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DebounceHelper(
    private val delayMs: Long = Constants.DEBOUNCE_DELAY_MS,
    private val scope: CoroutineScope
) {
    private var job: Job? = null

    fun debounce(action: suspend () -> Unit) {
        job?.cancel()
        job = scope.launch {
            delay(delayMs)
            action()
        }
    }
}
