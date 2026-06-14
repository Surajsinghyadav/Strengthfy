package com.example.strengthfy.koin

import com.example.strengthfy.DeviceVibrator
import com.example.strengthfy.VoiceCommand
import com.example.strengthfy.viewmodel.StrengthfyViewmodel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val modules = module{
    single { VoiceCommand(get()) }
    single { DeviceVibrator(get()) }

viewModel { StrengthfyViewmodel(get(), get(), get()) }


}