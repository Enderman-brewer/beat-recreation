package com.rebeat.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioTrack;
import android.util.Log;

/**
 * AudioTrack-based audio manager for beat-accurate gameplay.
 * Provides low-latency playback with playhead position tracking
 * for syncing note spawning to song beats.
 */
public class AudioManager {
    
    // Audio configuration for low-latency playback
    private static final int SAMPLE_RATE = 44100;
    private static final int CHANNEL_CONFIG = AudioChannelOut.STEREO;
    private static final int AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT;
    private static final int BUFFER_SIZE = AudioTrack.getBufferSize(
        SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT);
    
    private AudioTrack audioTrack;
    private boolean isPlaying;
    private long playheadPositionMs; // Current playback position in milliseconds
    private long songStartTimeMs; // When playback started (SystemClock.uptimeMillis())
    private float songTempoBPM = 120.0f; // Song BPM, will be set from beatmap
    private float noteSpeed = 10.8f; // Beat Saber default: 10.8 m/s
    
    private Context context;
    
    public AudioManager(Context context) {
        this.context = context;
        initializeAudioTrack();
    }
    
    private void initializeAudioTrack() {
        AudioAttributes audioAttrs = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build();
        
        try {
            audioTrack = new AudioTrack.Builder()
                .setAudioAttributes(audioAttrs)
                .setBufferSizeInBytes(BUFFER_SIZE)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(CHANNEL_CONFIG)
                .setAudioFormat(AUDIO_FORMAT)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build();
            
            // Set up position update listener
            audioTrack.setPositionNotificationPeriod(BUFFER_SIZE);
            audioTrack.setPlaybackPositionUpdateListener(new AudioTrack.OnPlaybackPositionUpdateListener() {
                @Override
                public void onPositionUpdate(AudioTrack track, int event, int timestamp) {
                    updatePlayhead(timestamp);
                }
            }, AudioTrack.POSITION_STREAM_INDEX);
            
        } catch (Exception e) {
            Log.e("AudioManager", "Failed to initialize AudioTrack", e);
        }
    }
    
    private void updatePlayhead(int timestamp) {
        // Update playhead position in milliseconds
        // timestamp is in the audio framework's clock
        playheadPositionMs = timestamp;
    }
    
    /** Start playback */
    public void start() {
        if (audioTrack != null && !isPlaying) {
            audioTrack.play();
            songStartTimeMs = System.currentTimeMillis();
            isPlaying = true;
        }
    }
    
    /** Stop playback */
    public void stop() {
        if (audioTrack != null && isPlaying) {
            audioTrack.stop();
            isPlaying = false;
        }
    }
    
    /** Seek to position in milliseconds */
    public void seekTo(long positionMs) {
        if (audioTrack != null) {
            audioTrack.seekTo(positionMs);
        }
    }
    
    /** Get current playhead position in milliseconds */
    public long getPlayheadPositionMs() {
        return playheadPositionMs;
    }
    
    /** Get song position in beats */
    public float getSongPositionBeats() {
        if (!isPlaying) return 0;
        long elapsedMs = System.currentTimeMillis() - songStartTimeMs;
        long totalMs = playheadPositionMs + elapsedMs;
        float beats = (totalMs / 1000.0f) * (songTempoBPM / 60.0f);
        return beats;
    }
    
    /** Set song tempo (BPM) from beatmap */
    public void setTempo(float bpm) {
        this.songTempoBPM = bpm;
    }
    
    /** Set note speed (m/s) - default 10.8 for Beat Saber accuracy */
    public void setNoteSpeed(float speed) {
        this.noteSpeed = speed;
    }
    
    /** Get current note speed */
    public float getNoteSpeed() {
        return noteSpeed;
    }
    
    /** Write PCM audio data to the track */
    public void writeAudioData(short[] data) {
        if (audioTrack != null && isPlaying) {
            audioTrack.write(data, 0, data.length);
        }
    }
    
    /** Generate a sine wave sample for beat detection */
    public short[] generateSineSample(float frequency, float durationMs) {
        int numSamples = (int) (SAMPLE_RATE * durationMs / 1000.0f);
        short[] samples = new short[numSamples];
        
        for (int i = 0; i < numSamples; i++) {
            double t = (double) i / SAMPLE_RATE;
            double value = Math.sin(2.0 * Math.PI * frequency * t);
            samples[i] = (short) (value * 30000); // amplitude
        }
        return samples;
    }
    
    /** Clean up resources */
    public void release() {
        if (audioTrack != null) {
            audioTrack.stop();
            audioTrack.release();
            audioTrack = null;
        }
        isPlaying = false;
    }
}