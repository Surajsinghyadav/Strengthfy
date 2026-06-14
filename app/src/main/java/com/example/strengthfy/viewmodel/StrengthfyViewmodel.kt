package com.example.strengthfy.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.strengthfy.DeviceVibrator
import com.example.strengthfy.StrengthifyService
import com.example.strengthfy.VoiceCommand
import com.example.strengthfy.data.ExerciseState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StrengthfyViewmodel(
    private val application: Application,
    private val deviceVibrator: DeviceVibrator,
    private val voiceCommand: VoiceCommand
) : AndroidViewModel(application) {

    private var _strengthifyUiState = MutableStateFlow(StrengthifyUiState())
    val strengthifyUiState = _strengthifyUiState.asStateFlow()

    init {
        viewModelScope.launch {
            StrengthifyService.isServiceRunning.collect { running ->
                _strengthifyUiState.update { it.copy(isServiceRunning = running) }
            }
        }


        viewModelScope.launch {
            StrengthifyService.currentRepsCount.collect { repCount->
                _strengthifyUiState.update { it.copy(currentRepsCount = repCount) }
            }


        }

        viewModelScope.launch {
            StrengthifyService.exerciseState.collect { state->
                _strengthifyUiState.update { it.copy(exerciseState = state) }
            }
        }
    }

    fun handleStartStopButton() {
        if (StrengthifyService.isServiceRunning.value) {
            stopService()
            _strengthifyUiState.update { it.copy(exerciseState = ExerciseState.READY) }

        } else {
            _strengthifyUiState.update { it.copy(currentRepsCount = 0) }
            StrengthifyService.StartService(
                application,
                (strengthifyUiState.value.initialDelayInStart * 1000).toLong(),
                (strengthifyUiState.value.positiveDelay * 1000).toLong(),
                (strengthifyUiState.value.negativeDelay * 1000).toLong(),
                (strengthifyUiState.value.bottomHoldDelay * 1000).toLong()
            )
        }
    }

    fun stopService(){
        StrengthifyService.StopService(application)
    }


    fun updateSelectedExercise(selectedExercise: Int){
        _strengthifyUiState.update { it.copy(selectedExercise = selectedExercise) }

    }

    fun updateWorkoutIntensity(workoutIntensity: Float){
        _strengthifyUiState.update { it.copy(workoutIntensity = workoutIntensity) }

    }


    fun updateWorkoutTimingOptions(index : Int, value : Double){
        when (index){
            0 -> _strengthifyUiState.update { it.copy(initialDelayInStart = value) }
            1 -> _strengthifyUiState.update { it.copy(positiveDelay = value.coerceAtLeast(.5)) }
            2 -> _strengthifyUiState.update { it.copy(negativeDelay = value.coerceAtLeast(.5)) }
            3 -> _strengthifyUiState.update { it.copy(bottomHoldDelay = value) }
        }
    }

}

data class StrengthifyUiState(
    val selectedExercise: Int = 0,
    val workoutIntensity: Float = .7f,
    val currentRepsCount : Int = 0,
    val maxRepsCount : Int = 12,
    val exerciseState: ExerciseState = ExerciseState.READY,
    val initialDelayInStart: Double = 5.0,
    val positiveDelay: Double = 2.0,
    val negativeDelay: Double = 2.0,
    val bottomHoldDelay: Double = 4.0,
    val isServiceRunning : Boolean = false

)