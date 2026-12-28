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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.haykal.pomodorpg.ui.theme.PomodoRPGTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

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

@Composable
fun TimerScreen(modifier: Modifier = Modifier) { //modifier: position and size from the caller
    var timeLeft by remember {mutableStateOf(1500)}
    val minutes = timeLeft/60
    val second = timeLeft%60
    Column(
        modifier = modifier.fillMaxSize(),          // use the whole screen
        verticalArrangement = Arrangement.Center,   // center vertically
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "%02d:%02d".format(minutes, second),
            fontSize = 45.sp
        )
        Button(onClick = {timeLeft = timeLeft-1}) {
            Text("MULAI")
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