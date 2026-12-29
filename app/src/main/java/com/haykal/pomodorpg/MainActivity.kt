package com.haykal.pomodorpg

import android.os.Bundle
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.haykal.pomodorpg.ui.theme.PomodoRPGTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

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

class TimerViewModel : ViewModel() {
    private val _timeLeft = MutableStateFlow(1500)
    val timeLeft = _timeLeft.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning = _isRunning.asStateFlow()

    fun toggle() { _isRunning.value = !_isRunning.value }
    fun tick() { _timeLeft.value = _timeLeft.value - 1 }
    fun reset () {
        _isRunning.value = false //stop the timer
        _timeLeft.value = 1500 //back to 25:00
    }
}

@Composable
fun TimerScreen(modifier: Modifier = Modifier, viewModel: TimerViewModel = viewModel()) { //modifier: position and size from the caller
    val timeLeft by viewModel.timeLeft.collectAsStateWithLifecycle()
    val isRunning by viewModel.isRunning.collectAsStateWithLifecycle()
    LaunchedEffect(isRunning) {
        while (isRunning && timeLeft > 0) {
            delay(1000)
            viewModel.tick()
        }
    }
    val minutes = timeLeft / 60
    val second = timeLeft % 60
    Column(
        modifier = modifier.fillMaxSize(),          // use the whole screen
        verticalArrangement = Arrangement.Center,   // center vertically
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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