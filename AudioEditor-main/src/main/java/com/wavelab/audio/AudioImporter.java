package com.wavelab.audio;
import javax.sound.sampled.*;
import java.io.*;

public class AudioImporter {

    public AudioBuffer importAudio(String path) {
        if (path == null) {
            throw new IllegalArgumentException("Path Not Found");
        }
        File audio = new File(path);
        if (audio.exists() == false) {
            throw new IllegalArgumentException("File Doesn't Exist");
        }

        try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(audio)) {
            AudioFormat format = audioStream.getFormat();
            if (format.getChannels() == 1 || format.getChannels() == 2) {
            } else {
                throw new UnsupportedAudioFileException("Incompatible Channels");
            }

            if (format.getSampleRate() <= 0) {
                throw new UnsupportedAudioFileException("Invalid Sample Rate");
            }
            if (format.getSampleSizeInBits() != 16) {
                throw new UnsupportedAudioFileException("Incompatible Sample Size");
            }

            if (format.getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED)) {
            } else {
                throw new UnsupportedAudioFileException("Incompatible Encoding");
            }

            if (format.isBigEndian()) {
                throw new UnsupportedAudioFileException("Incompatible Byte Order");
            }
            if (format.getFrameSize() != (format.getChannels() * 2)) {
                throw new UnsupportedAudioFileException("Incompatible Frame Size");
            }

            byte a[] = new byte[4096];
            int count = audioStream.read(a);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            while (count != -1) {
                for (int i = 0; i < count; i++) {
                    out.write(a[i]);
                }
                count = audioStream.read(a);
            }
            byte b[] = out.toByteArray();
            if (b.length % format.getFrameSize() != 0) {
                throw new IllegalArgumentException("Invalid Length");
            }

            float samples[] = new float[b.length / 2];

            for (int i = 0, j = 0; i < samples.length; i++, j = j + 2) {
                int low = b[j] & 0xFF;
                int high = b[j + 1] & 0xFF;
                short sample = (short) (high << 8 | low);
                samples[i] = sample / 32768.0f;
            }

            return new AudioBuffer(samples, format.getChannels(), (int) format.getSampleRate());

        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to Read File: " + audio.getName() + " " + e);
        } catch (UnsupportedAudioFileException e) {
            throw new IllegalArgumentException("Unsupported Audio File: " + audio.getName() + " " + e);
        }

    }

}
