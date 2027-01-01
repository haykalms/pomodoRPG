package com.haykal.pomodorpg

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimerViewModel : ViewModel() {
    private val _phase = MutableStateFlow(Phase.FOCUS)
    val phase = _phase.asStateFlow()
    private val _timeLeft = MutableStateFlow(Phase.FOCUS.seconds)
    private val _isRunning = MutableStateFlow(false)
    val isRunning = _isRunning.asStateFlow()
    val timeLeft = _timeLeft.asStateFlow()
    private var endTime = 0L           // when the phase must finish (ms)
    private var timerJob: Job? = null  // the running loop, so we can stop it
    private fun nextPhase() {
        _isRunning.value = false
        _phase.value = if (_phase.value == Phase.FOCUS) Phase.BREAK else Phase.FOCUS
        _timeLeft.value = _phase.value.seconds
    }
    fun toggle() {
        if (_isRunning.value) pause() else start()
    }
    private fun start() {
        _isRunning.value = true
        endTime = SystemClock.elapsedRealtime() + _timeLeft.value * 1000L
        timerJob = viewModelScope.launch {
            while (SystemClock.elapsedRealtime() < endTime) {
                val millisLeft = endTime - SystemClock.elapsedRealtime()
                _timeLeft.value = ((millisLeft + 999) / 1000).toInt()  // round up
                delay(200)             // only refreshes the screen, not the clock
            }
            nextPhase()
        }
    }
    private fun pause() {
        timerJob?.cancel()
        _isRunning.value = false
    }
    fun reset () {
        pause()
        _timeLeft.value = _phase.value.seconds
    }
}
