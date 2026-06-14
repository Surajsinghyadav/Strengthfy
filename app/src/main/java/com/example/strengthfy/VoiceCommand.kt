package com.example.strengthfy

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale

class VoiceCommand(context: Context) : TextToSpeech.OnInitListener {

    private var tss: TextToSpeech? = null
    private val TAG = "VoiceCommand"

    init {
        tss = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tss?.language = Locale.US
            tss?.setPitch(1f)
            tss?.setSpeechRate(1.1f)

            // Try setting a specific voice once the engine is initialized
            // You can pass "female" or "male" here
            setVoiceByGender("female")
        } else {
            Log.e(TAG, "TTS Initialization failed!")
        }
    }

    fun setVoiceByGender(genderKeyword: String) {
        try {
            val availableVoices = tss?.voices ?: return

            // Filter voices that match our locale (US English)
            val englishVoices = availableVoices.filter {
                it.locale.language == Locale.US.language
            }

            // Look for a voice name that contains our keyword (e.g., "male" or "female")
            val targetVoice = englishVoices.firstOrNull { voice ->
                voice.name.contains(genderKeyword, ignoreCase = true)
            }

            if (targetVoice != null) {
                tss?.voice = targetVoice
                Log.d(TAG, "Successfully set voice to: ${targetVoice.name}")
            } else {
                Log.d(TAG, "Could not find a $genderKeyword voice. Using default.")
            }

            // Optional: Log all available English voices so you can see their exact names
            englishVoices.forEach {
                Log.d(TAG, "Available Voice: ${it.name}")
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error setting voice: ${e.message}")
        }
    }

    fun triggerVoice(text: String) {
        tss?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "WorkOutVoiceCommands")
    }

    fun stop() {
        tss?.stop()
    }

    fun shutDown() {
        tss?.shutdown()
    }
}