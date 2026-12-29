package com.example.parisrunner;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DialogueVoiceSystem {
    private final ExecutorService audioExecutor = Executors.newSingleThreadExecutor();
    private float cooldown = 0f;
    private volatile boolean released = false;

    public void update(float dt) {
        if (cooldown > 0f) {
            cooldown = Math.max(0f, cooldown - dt);
        }
    }

    public void onCharTyped(CharacterProfile.Type speaker, boolean betrayalScene, char ch) {
        if (released || cooldown > 0f || Character.isWhitespace(ch)) return;

        float baseFreq = betrayalScene
            ? 240f
            : (speaker == CharacterProfile.Type.MARIE ? 620f : 430f);

        float jitter = ((ch % 5) - 2) * 28f;
        float freq = Math.max(180f, Math.min(920f, baseFreq + jitter));
        int durationMs = betrayalScene ? 55 : 38;

        cooldown = betrayalScene ? 0.08f : 0.06f;
        playToneAsync(freq, durationMs, betrayalScene ? 0.14f : 0.10f);
    }

    private void playToneAsync(float freqHz, int durationMs, float volume) {
        audioExecutor.execute(() -> {
            if (released) return;
            int sampleRate = 22050;
            int count = Math.max(1, (sampleRate * durationMs) / 1000);
            short[] pcm = new short[count];

            for (int i = 0; i < count; i++) {
                float env = 1f - (i / (float) count);
                double angle = 2.0 * Math.PI * i * freqHz / sampleRate;
                double wave = Math.sin(angle) >= 0 ? 1.0 : -1.0;
                pcm[i] = (short) (wave * env * volume * Short.MAX_VALUE);
            }

            AudioTrack track = null;
            try {
                track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build())
                    .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                    .setBufferSizeInBytes(pcm.length * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();

                track.write(pcm, 0, pcm.length);
                track.play();
                Thread.sleep(durationMs + 10L);
            } catch (Exception ignored) {
            } finally {
                if (track != null) {
                    try {
                        track.stop();
                    } catch (Exception ignored) {
                    }
                    track.release();
                }
            }
        });
    }

    public void release() {
        released = true;
        audioExecutor.shutdownNow();
    }
}
