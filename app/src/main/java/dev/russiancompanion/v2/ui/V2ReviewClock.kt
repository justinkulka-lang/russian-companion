package dev.russiancompanion.v2.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.time.LocalDate
import kotlinx.coroutines.delay

/** Refresh due queries while visible; scheduling remains a durable accepted-answer operation. */
@Composable
internal fun rememberReviewMinute(): Long {
    val minute by produceState(System.currentTimeMillis() / 60_000) {
        while (true) {
            delay(60_000)
            value = System.currentTimeMillis() / 60_000
        }
    }
    return minute
}

/** Sample the device's local date again on resume and while a screen stays open across midnight. */
@Composable
internal fun rememberStudyDay(): Long {
    val owner = LocalLifecycleOwner.current
    var day by remember { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) day = LocalDate.now().toEpochDay()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(owner) {
        while (true) {
            delay(1000)
            day = LocalDate.now().toEpochDay()
        }
    }
    return day
}
