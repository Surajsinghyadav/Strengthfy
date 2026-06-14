package com.example.strengthfy.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Exercise(val name: String, val icon: ImageVector)

data class PhaseTime(
    val label: String,
    val shortLabel: String,
    val seconds: Double,
    val color: Color
)

enum class ExerciseState(){
    READY,
    UP,
    DOWN,
    HOLD
}

