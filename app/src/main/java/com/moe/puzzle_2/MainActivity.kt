package com.moe.puzzle_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.moe.puzzle_2.presentation.puzzle.PuzzleRoute
import com.moe.puzzle_2.ui.theme.Puzzle2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Puzzle2Theme {
                PuzzleRoute()
            }
        }
    }
}
