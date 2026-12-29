package com.example.parisrunner;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;

public class SoundFX {
    private ToneGenerator toneGen;

    public SoundFX(Context context) {
        try {
            toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 45);
        } catch (RuntimeException ignored) {
            toneGen = null;
        }
    }

    public void playCheckpoint() {
        if (toneGen == null) return;
        try {
            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 90);
        } catch (RuntimeException ignored) {
        }
    }

    public void playJump() {
        if (toneGen == null) return;
        try {
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 55);
        } catch (RuntimeException ignored) {
        }
    }

    public void playBetrayalCue() {
        if (toneGen == null) return;
        try {
            toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 180);
        } catch (RuntimeException ignored) {
        }
    }

    public void release() {
        if (toneGen != null) {
            try {
                toneGen.release();
            } catch (RuntimeException ignored) {
            }
            toneGen = null;
        }
    }
}
