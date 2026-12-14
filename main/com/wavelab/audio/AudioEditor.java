package com.wavelab.audio;
public class AudioEditor {

    public AudioBuffer trim(AudioBuffer buffer, int start, int end) {
        if (buffer == null) {
            throw new IllegalArgumentException("Invalid Sample Input");
        }
        if (start < 0 || end < 0 || start >= end) {
            throw new IllegalArgumentException("Invalid Input");
        }
        if (start > buffer.getLength() - 1 || end > buffer.getLength()) {
            throw new IllegalArgumentException("Invalid Input");
        }

        float sample[] = new float[(end - start) * buffer.getChannels()];
        int count = 0;
        for (int i = start; i < end; i++) {
            for (int j = 0; j < buffer.getChannels(); j++)
                sample[count++] = buffer.getSample(i, j);
        }
        AudioBuffer trimmer = new AudioBuffer(sample, buffer.getChannels(), buffer.getSampleRate());
        return trimmer;
    }

    public AudioBuffer[] split(AudioBuffer buffer, int position) {
        if (buffer == null) {
            throw new IllegalArgumentException("Invalid Sample Input");
        }
        ;
        if (position < 0 || position > buffer.getLength()) {
            throw new IllegalArgumentException("Invalid Sample Input");
        }

        AudioBuffer a1;
        AudioBuffer a2;

        if (position == 0) {
            a1 = new AudioBuffer(new float[0], buffer.getChannels(), buffer.getSampleRate());
        } else {
            a1 = trim(buffer, 0, position);
        }
        if (position == buffer.getLength()) {
            a2 = new AudioBuffer(new float[0], buffer.getChannels(), buffer.getSampleRate());
        } else {
            a2 = trim(buffer, position, buffer.getLength());
        }

        AudioBuffer a[] = { a1, a2 };
        return a;

    }

    public AudioBuffer merge(AudioBuffer first, AudioBuffer second) {
        if (first == null || second == null) {
            throw new IllegalArgumentException("Invalid Input");
        }
        if (first.getChannels() != second.getChannels()) {
            throw new IllegalArgumentException("Incompatible Channels");
        }
        if (first.getSampleRate() != second.getSampleRate()) {
            throw new IllegalArgumentException("Incompatible Sample Rate");
        }

        int frames = first.getLength() + second.getLength();
        float sample[] = new float[frames * first.getChannels()];
        int count = 0;

        for (int i = 0; i < first.getLength(); i++) {
            for (int j = 0; j < first.getChannels(); j++)
                sample[count++] = first.getSample(i, j);
        }

        for (int i = 0; i < second.getLength(); i++) {
            for (int j = 0; j < second.getChannels(); j++)
                sample[count++] = second.getSample(i, j);
        }

        AudioBuffer merged = new AudioBuffer(sample, first.getChannels(), first.getSampleRate());
        return merged;

    }

}
