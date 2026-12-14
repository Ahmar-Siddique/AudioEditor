package com.wavelab.audio;
import java.util.Arrays;

public class AudioBuffer {
    private float samples[];
    private int channels;
    private int sampleRate;

    public AudioBuffer(float samples[], int channels, int sampleRate) {
        if (0 < channels && channels <= 2) {
            this.channels = channels;
        } else {
            throw new IllegalArgumentException("Invalid Input");
        }

        if (samples != null && samples.length % channels == 0) {
            this.samples = Arrays.copyOf(samples, samples.length);
        } else {
            throw new IllegalArgumentException("Invalid Input");
        }

        if (sampleRate > 0) {
            this.sampleRate = sampleRate;
        } else {
            throw new IllegalArgumentException("Invalid Input");
        }
    }

    public AudioBuffer copy() {
        return new AudioBuffer(this.samples, this.channels, this.sampleRate);
    }

    public int getLength() {
        int length = samples.length / channels;
        return length;
    }

    public float getSample(int frame, int channel) {
        if (frame > getLength() - 1 || frame < 0) {
            throw new IllegalArgumentException("Invalid Frame Input");
        }
        if (channel > getChannels() - 1 || channel < 0) {
            throw new IllegalArgumentException("Invalid Channel Input");
        }
        return samples[(frame * channels) + channel];
    }

    public void setSample(int frame, int channel, float value) {
        if (frame > getLength() - 1 || frame < 0) {
            throw new IllegalArgumentException("Invalid Frame Input");
        }
        if (channel > getChannels() - 1 || channel < 0) {
            throw new IllegalArgumentException("Invalid Channel Input");
        }
        samples[(frame * channels) + channel] = value;
    }

    public int getChannels() {
        return channels;
    }

    public int getSampleRate() {
        return sampleRate;
    }

}
