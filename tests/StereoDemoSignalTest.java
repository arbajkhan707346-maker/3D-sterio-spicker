package com.threestereo.speaker;

public final class StereoDemoSignalTest {
    private StereoDemoSignalTest() {
    }

    public static void main(String[] args) {
        int sampleRate = 44100;
        short[] samples = StereoDemoSignal.create(sampleRate, 4);
        require(samples.length == sampleRate * 4 * 2, "stereo frame count is incorrect");

        boolean hasSignal = false;
        boolean channelsDiffer = false;
        for (int frame = 0; frame < samples.length / 2; frame++) {
            short left = samples[frame * 2];
            short right = samples[frame * 2 + 1];
            hasSignal |= left != 0 || right != 0;
            channelsDiffer |= left != right;
            require(left != Short.MIN_VALUE && right != Short.MIN_VALUE,
                    "PCM sample overflowed");
        }
        require(hasSignal, "generated audio is silent");
        require(channelsDiffer, "left and right channels are identical");

        expectInvalidInput(0, 1);
        expectInvalidInput(44100, 0);
        System.out.println("Stereo demo signal checks passed.");
    }

    private static void expectInvalidInput(int sampleRate, int durationSeconds) {
        try {
            StereoDemoSignal.create(sampleRate, durationSeconds);
            throw new AssertionError("invalid input was accepted");
        } catch (IllegalArgumentException expected) {
            // Expected validation path.
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
