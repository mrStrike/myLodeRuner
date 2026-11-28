package com.example.myloderuner.game

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object SoundManager {
    private var toneGenerator: ToneGenerator? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        scope.launch {
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun play(toneType: Int, durationMs: Int) {
        scope.launch {
            try {
                toneGenerator?.startTone(toneType, durationMs)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playDig() {
        play(ToneGenerator.TONE_PROP_BEEP, 60)
    }

    fun playGold() {
        play(ToneGenerator.TONE_DTMF_A, 80)
    }

    fun playStep() {
        play(ToneGenerator.TONE_PROP_PROMPT, 20)
    }

    fun playLadder() {
        play(ToneGenerator.TONE_PROP_ACK, 20)
    }

    fun playRope() {
        play(ToneGenerator.TONE_PROP_BEEP2, 20)
    }

    fun playDeath() {
        play(ToneGenerator.TONE_SUP_ERROR, 300)
    }

    fun playVictory() {
        play(ToneGenerator.TONE_PROP_BEEP2, 400)
    }
}
