package com.haykal.pomodorpg

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.haykal.pomodorpg.ui.theme.PomodoRPGTheme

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