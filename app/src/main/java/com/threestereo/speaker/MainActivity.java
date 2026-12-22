package com.threestereo.speaker;

import android.app.Activity;
import android.media.AudioAttributes;
import android.media.AudioDeviceInfo;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int SAMPLE_RATE = 44100;
    private static final int ROUTE_CHECK_INTERVAL_MS = 250;
    private static final int MAX_ROUTE_CHECKS = 8;

    private Button toggleButton;
    private TextView statusText;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private AudioTrack earpieceTrack;
    private AudioTrack speakerTrack;
    private boolean playing;
    private boolean outputConfirmed;
    private int routeCheckCount;
    private final Runnable routeCheck = this::checkRoutes;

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
            AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
            AudioDeviceInfo earpiece = findBuiltInDevice(
                    audioManager, AudioDeviceInfo.TYPE_BUILTIN_EARPIECE);
            AudioDeviceInfo speaker = findBuiltInDevice(
                    audioManager, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER);
            if (earpiece == null || speaker == null) {
                showRouteFailure();
                return;
            }

            short[] samples = StereoDemoSignal.create(SAMPLE_RATE, 4);
            earpieceTrack = createTrack(samples);
            speakerTrack = createTrack(samples);
            if (!earpieceTrack.setPreferredDevice(earpiece)
                    || !speakerTrack.setPreferredDevice(speaker)) {
                stopDemo();
                showRouteFailure();
                return;
            }

            earpieceTrack.play();
            speakerTrack.play();
            playing = true;
            outputConfirmed = false;
            routeCheckCount = 0;
            updateUi();
            handler.postDelayed(routeCheck, ROUTE_CHECK_INTERVAL_MS);
        } catch (RuntimeException exception) {
            stopDemo();
            updateUi();
            Toast.makeText(this, R.string.audio_start_error, Toast.LENGTH_LONG).show();
        }
    }

    private void stopDemo() {
        handler.removeCallbacks(routeCheck);
        playing = false;
        outputConfirmed = false;
        releaseTracks();
        updateUi();
    }

    private AudioTrack createTrack(short[] samples) {
        AudioTrack track = new AudioTrack.Builder()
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
        try {
            int written = track.write(samples, 0, samples.length);
            if (written != samples.length) {
                throw new IllegalStateException("Could not load the complete stereo demo");
            }
            int loopResult = track.setLoopPoints(0, samples.length / 2, -1);
            if (loopResult != AudioTrack.SUCCESS) {
                throw new IllegalStateException("Could not start the stereo demo loop");
            }
            return track;
        } catch (RuntimeException exception) {
            track.release();
            throw exception;
        }
    }

    private AudioDeviceInfo findBuiltInDevice(AudioManager audioManager, int type) {
        for (AudioDeviceInfo device : audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)) {
            if (device.getType() == type) {
                return device;
            }
        }
        return null;
    }

    private void checkRoutes() {
        if (!playing) {
            return;
        }

        AudioDeviceInfo earpieceRoute = earpieceTrack.getRoutedDevice();
        AudioDeviceInfo speakerRoute = speakerTrack.getRoutedDevice();
        if (earpieceRoute != null && speakerRoute != null
                && earpieceRoute.getType() == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
                && speakerRoute.getType() == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) {
            outputConfirmed = true;
            updateUi();
            return;
        }

        routeCheckCount++;
        if (routeCheckCount < MAX_ROUTE_CHECKS) {
            handler.postDelayed(routeCheck, ROUTE_CHECK_INTERVAL_MS);
            return;
        }

        stopDemo();
        showRouteFailure();
    }

    private void showRouteFailure() {
        Toast.makeText(this, R.string.dual_route_unavailable, Toast.LENGTH_LONG).show();
    }

    private void releaseTracks() {
        releaseTrack(earpieceTrack);
        releaseTrack(speakerTrack);
        earpieceTrack = null;
        speakerTrack = null;
    }

    private void releaseTrack(AudioTrack track) {
        if (track != null) {
            if (track.getPlayState() == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop();
            }
            track.release();
        }
    }

    private void updateUi() {
        toggleButton.setText(playing ? R.string.turn_off : R.string.turn_on);
        int status = !playing
                ? R.string.status_off
                : outputConfirmed ? R.string.status_on : R.string.status_checking;
        statusText.setText(status);
    }

    @Override
    protected void onStop() {
        stopDemo();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        releaseTracks();
        super.onDestroy();
    }
}
