package com.wavelab.audio;

public class EchoEffect implements AudioEffect {
    private double delaySeconds;
    private double decay;

    public EchoEffect(double delaySeconds, double decay) {
        setDelaySeconds(delaySeconds);
        setDecay(decay);
    }

    @Override
    public AudioBuffer process(AudioBuffer input) {
        if (input == null) {
            throw new IllegalArgumentException("AudioBuffer cannot be null.");
        }
        int frames = input.getLength();
        int channels = input.getChannels();
        int sampleRate = input.getSampleRate();
        double calculatedDelay = delaySeconds * sampleRate;
        if (!Double.isFinite(calculatedDelay) || calculatedDelay > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("delay is too large.");
        }
        long roundedDelay = Math.round(calculatedDelay);
        if (roundedDelay > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Rounded delay is out of valid range.");
        }
        int delayFrames = (int) roundedDelay;
        AudioBuffer processedBuffer = input.copy();

        for (int frame = 0; frame < frames; frame++) {
            for (int channel = 0; channel < channels; channel++) {
                float originalSample = input.getSample(frame, channel);
                int delayedFrame = frame - delayFrames;
                float delayedSample = 0.0f;
                if (delayedFrame >= 0) {
                    delayedSample = input.getSample(delayedFrame, channel);
                }
                double output = originalSample + (delayedSample * decay);
                float clippedOutput = (float) Math.min(1.0, Math.max(-1.0, output));
                processedBuffer.setSample(frame, channel, clippedOutput);
            }
        }
        return processedBuffer;
    }

    public void setDelaySeconds(double delaySeconds) {
        if (!Double.isFinite(delaySeconds) || delaySeconds <= 0.0) {
            throw new IllegalArgumentException("Delay must be positive and finite.");
        }
        this.delaySeconds = delaySeconds;
    }

    public double getDelaySeconds() {
        return delaySeconds;
    }

    public void setDecay(double decay) {
        if (!Double.isFinite(decay) || decay < 0.0 || decay > 1.0) {
            throw new IllegalArgumentException("Decay must be between 0.0 and 1.0.");
        }
        this.decay = decay;
    }

    public double getDecay() {
        return decay;
    }
}
