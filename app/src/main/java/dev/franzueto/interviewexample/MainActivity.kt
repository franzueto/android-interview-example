package dev.franzueto.interviewexample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import dev.franzueto.interviewexample.presentation.TodoNavGraph
import dev.franzueto.interviewexample.ui.theme.InterviewExampleTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InterviewExampleTheme {
                TodoNavGraph()
            }
        }
    }
}
