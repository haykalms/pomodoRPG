package com.haykal.pomodorpg

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.haykal.pomodorpg.ui.theme.PomodoRPGTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PomodoRPGTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TimerScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

enum class Phase(val seconds: Int) {
    FOCUS(10),
    BREAK(5)
}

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

@Composable
fun TimerScreen(modifier: Modifier = Modifier, viewModel: TimerViewModel = viewModel()) { //modifier: position and size from the caller
    val timeLeft by viewModel.timeLeft.collectAsStateWithLifecycle()
    val isRunning by viewModel.isRunning.collectAsStateWithLifecycle()
    val phase by viewModel.phase.collectAsStateWithLifecycle()
    val minutes = timeLeft / 60
    val second = timeLeft % 60
    Column(
        modifier = modifier.fillMaxSize(),          // use the whole screen
        verticalArrangement = Arrangement.Center,   // center vertically
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = phase.name)
        Text(
            text = "%02d:%02d".format(minutes, second),
            fontSize = 45.sp
        )
        Button(onClick = { viewModel.toggle() }) {
            Text(if (isRunning) "PAUSE" else "MULAI")
        }
        Button(onClick = { viewModel.reset() }) {
            Text("RESET")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TimeScreenPreview() {
    PomodoRPGTheme {
        TimerScreen()
    }
}