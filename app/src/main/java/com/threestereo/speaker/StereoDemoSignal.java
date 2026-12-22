package com.threestereo.speaker;

/** Creates a short looping stereo sample for the in-app speaker demo. */
public final class StereoDemoSignal {
    private static final double PAN_CYCLES_PER_SECOND = 0.25;
    private static final double CROSSFEED = 0.10;
    private static final double INTERAURAL_DELAY_SECONDS = 0.006;

    private StereoDemoSignal() {
    }

    public static short[] create(int sampleRate, int durationSeconds) {
        if (sampleRate <= 0 || durationSeconds <= 0) {
            throw new IllegalArgumentException("Sample rate and duration must be positive");
        }

        int frames = Math.multiplyExact(sampleRate, durationSeconds);
        short[] samples = new short[Math.multiplyExact(frames, 2)];
        int delayFrames = Math.max(1, (int) (sampleRate * INTERAURAL_DELAY_SECONDS));

        for (int frame = 0; frame < frames; frame++) {
            double time = (double) frame / sampleRate;
            double tone = 0.28 * Math.sin(2.0 * Math.PI * 330.0 * time)
                    + 0.16 * Math.sin(2.0 * Math.PI * 494.0 * time);
            double pan = Math.sin(2.0 * Math.PI * PAN_CYCLES_PER_SECOND * time);
            double leftGain = Math.sqrt((1.0 - pan) * 0.5);
            double rightGain = Math.sqrt((1.0 + pan) * 0.5);

            double delayedTone = frame >= delayFrames
                    ? toneAt(frame - delayFrames, sampleRate)
                    : 0.0;
            double left = tone * leftGain + delayedTone * rightGain * CROSSFEED;
            double right = tone * rightGain + delayedTone * leftGain * CROSSFEED;

            samples[frame * 2] = toPcm16(left);
            samples[frame * 2 + 1] = toPcm16(right);
        }
        return samples;
    }

    private static double toneAt(int frame, int sampleRate) {
        double time = (double) frame / sampleRate;
        return 0.28 * Math.sin(2.0 * Math.PI * 330.0 * time)
                + 0.16 * Math.sin(2.0 * Math.PI * 494.0 * time);
    }

    private static short toPcm16(double sample) {
        double bounded = Math.max(-1.0, Math.min(1.0, sample));
        return (short) Math.round(bounded * Short.MAX_VALUE);
    }
}
