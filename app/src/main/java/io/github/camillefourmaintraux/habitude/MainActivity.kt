package io.github.camillefourmaintraux.habitude

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.camillefourmaintraux.habitude.ui.tasks.TaskListRoute
import io.github.camillefourmaintraux.habitude.ui.theme.HabitudeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitudeTheme {
                TaskListRoute()
            }
        }
    }
}