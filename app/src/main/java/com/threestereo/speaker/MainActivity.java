package com.threestereo.speaker;

import android.app.Activity;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int SAMPLE_RATE = 44100;

    private Button toggleButton;
    private TextView statusText;
    private AudioTrack audioTrack;
    private boolean playing;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toggleButton = findViewById(R.id.toggle_button);
        statusText = findViewById(R.id.status_text);
        toggleButton.setOnClickListener(view -> {
            if (playing) {
                stopDemo();
            } else {
                startDemo();
            }
        });
        updateUi();
    }

    private void startDemo() {
        try {
            short[] samples = StereoDemoSignal.create(SAMPLE_RATE, 4);
            audioTrack = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setSampleRate(SAMPLE_RATE)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build())
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(samples.length * 2)
                    .build();

            int written = audioTrack.write(samples, 0, samples.length);
            if (written != samples.length) {
                throw new IllegalStateException("Could not load the complete stereo demo");
            }
            int loopResult = audioTrack.setLoopPoints(0, samples.length / 2, -1);
            if (loopResult != AudioTrack.SUCCESS) {
                throw new IllegalStateException("Could not start the stereo demo loop");
            }
            audioTrack.play();
            playing = true;
            updateUi();
        } catch (RuntimeException exception) {
            releaseTrack();
            playing = false;
            updateUi();
            Toast.makeText(this, R.string.audio_start_error, Toast.LENGTH_LONG).show();
        }
    }

    private void stopDemo() {
        playing = false;
        releaseTrack();
        updateUi();
    }

    private void releaseTrack() {
        if (audioTrack != null) {
            if (audioTrack.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                audioTrack.stop();
            }
            audioTrack.release();
            audioTrack = null;
        }
    }

    private void updateUi() {
        toggleButton.setText(playing ? R.string.turn_off : R.string.turn_on);
        statusText.setText(playing ? R.string.status_on : R.string.status_off);
    }

    @Override
    protected void onStop() {
        stopDemo();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        releaseTrack();
        super.onDestroy();
    }
}
