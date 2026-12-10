package com.hehe.planduh.util

import java.time.LocalDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** The device's current local date and time (system time zone). */
fun deviceNow(): LocalDateTime = LocalDateTime.now()

/**
 * Emits the device time right away, then again at the start of every minute, so "next class",
 * countdowns and the highlighted day stay in sync with the phone clock while the screen is open.
 * The time is read again on every tick, so a change of the phone's clock or time zone shows up too.
 */
fun deviceMinuteTicker(now: () -> LocalDateTime = ::deviceNow): Flow<LocalDateTime> = flow {
    while (true) {
        val current = now()
        emit(current)
        val intoMinuteMs = current.second * 1_000L + current.nano / 1_000_000L
        delay((60_000L - intoMinuteMs).coerceAtLeast(1L))
    }
}
