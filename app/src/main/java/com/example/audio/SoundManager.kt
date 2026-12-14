package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.R
import java.util.Locale

/**
 * SoundManager handles all audio feedback for Fun Kids:
 * 1. Short sound effects (button click, cheerful "yay/ding", gentle "boing") via [SoundPool].
 * 2. Looping background music via [MediaPlayer].
 * 3. Spoken voice clues (e.g., animal sounds and encouraging words) via Android [TextToSpeech].
 *
 * ============================================================================
 * HOW TO ADD YOUR OWN CUSTOM .MP3 SOUND FILES:
 * ============================================================================
 * 1. Place your custom .mp3 files inside:
 *      app/src/main/res/raw/
 *    Note: Android resource filenames must be lowercase letters, digits, or underscores only.
 *    Example files:
 *      - app/src/main/res/raw/bgm_playful.mp3   (Background music loop)
 *      - app/src/main/res/raw/sfx_ding.mp3      (Correct answer "yay / ding")
 *      - app/src/main/res/raw/sfx_boing.mp3     (Wrong answer gentle "boing")
 *      - app/src/main/res/raw/sfx_click.mp3     (Button tap sound)
 * 2. Replace the bundled .wav files in res/raw/ with your .mp3 files using the SAME base name
 *    (Android's R.raw.<name> works identically for .mp3, .wav, and .ogg — just don't keep both
 *    a .wav and .mp3 with the exact same base name in res/raw/).
 * 3. For per-animal sound effects (e.g., lion_roar.mp3, cat_meow.mp3), add them to res/raw/
 *    and pass their R.raw.* resource ID into playRawEffect(resId).
 * ============================================================================
 */
class SoundManager(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext

    private val soundPool: SoundPool
    private var clickSoundId: Int = 0
    private var dingSoundId: Int = 0
    private var boingSoundId: Int = 0
    private val loadedSounds = mutableSetOf<Int>()

    private var bgmPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    @Volatile
    var isMuted: Boolean = false
        private set

    init {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedSounds.add(sampleId)
            }
        }

        // Load bundled sound effects from app/src/main/res/raw/
        clickSoundId = soundPool.load(appContext, R.raw.sfx_click, 1)
        dingSoundId = soundPool.load(appContext, R.raw.sfx_ding, 1)
        boingSoundId = soundPool.load(appContext, R.raw.sfx_boing, 1)

        // Initialize TextToSpeech for gentle spoken animal clues & prompts
        try {
            tts = TextToSpeech(appContext, this)
        } catch (e: Exception) {
            Log.w(TAG, "TextToSpeech unavailable on this device", e)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            isTtsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
            tts?.setPitch(1.15f)
            tts?.setSpeechRate(0.95f)
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            pauseBackgroundMusic()
            tts?.stop()
        } else {
            startBackgroundMusic()
        }
    }

    fun startBackgroundMusic() {
        if (isMuted) return
        try {
            if (bgmPlayer == null) {
                bgmPlayer = MediaPlayer.create(appContext, R.raw.bgm_playful)?.apply {
                    isLooping = true
                    setVolume(0.28f, 0.28f)
                }
            }
            bgmPlayer?.let { player ->
                if (!player.isPlaying) {
                    player.start()
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to start background music", e)
        }
    }

    fun pauseBackgroundMusic() {
        try {
            bgmPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to pause background music", e)
        }
    }

    fun playClick() {
        if (isMuted) return
        if (loadedSounds.contains(clickSoundId)) {
            soundPool.play(clickSoundId, 0.7f, 0.7f, 1, 0, 1.0f)
        }
    }

    fun playYayDing() {
        if (isMuted) return
        if (loadedSounds.contains(dingSoundId)) {
            soundPool.play(dingSoundId, 0.95f, 0.95f, 2, 0, 1.0f)
        }
    }

    fun playBoing() {
        if (isMuted) return
        if (loadedSounds.contains(boingSoundId)) {
            soundPool.play(boingSoundId, 0.85f, 0.85f, 2, 0, 1.0f)
        }
    }

    /**
     * Speaks a cheerful voice clue (e.g., "Meow! Who says meow?") using TextToSpeech.
     * You can also replace this with custom .mp3 playback via MediaPlayer for animal sounds.
     */
    fun speakClue(text: String) {
        if (isMuted || !isTtsReady) return
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "clue_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.w(TAG, "TTS speak failed", e)
        }
    }

    fun release() {
        try {
            bgmPlayer?.stop()
            bgmPlayer?.release()
            bgmPlayer = null
        } catch (_: Exception) {
        }
        try {
            soundPool.release()
        } catch (_: Exception) {
        }
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
        } catch (_: Exception) {
        }
    }

    private companion object {
        const val TAG = "SoundManager"
    }
}
