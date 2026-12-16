package com.wavelab.audio;
import java.io.*;
import javax.sound.sampled.*;

public class AudioExporter {

    public void exportAudio(AudioBuffer buffer, String path) throws IOException {
        if (buffer == null) {
            throw new IllegalArgumentException("Invalid AudioBuffer");
        }
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Invalid Path");
        }
        File destination = new File(path);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; i < buffer.getLength(); i++) {
            for (int j = 0; j < buffer.getChannels(); j++) {
                float sample = buffer.getSample(i, j);
                int pcm = (int) Math.round(sample * 32768.0);
                if (pcm > 32767) {
                    pcm = 32767;
                }
                if (pcm < -32768) {
                    pcm = -32768;
                }

                out.write(pcm & 0xFF);
                out.write((pcm >> 8) & 0xFF);
            }
        }
        AudioFormat format = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, buffer.getSampleRate(), 16,
                buffer.getChannels(), buffer.getChannels() * 2, buffer.getSampleRate(), false);

        byte b[] = out.toByteArray();
        ByteArrayInputStream inputStream = new ByteArrayInputStream(b);
        AudioInputStream input = new AudioInputStream(inputStream, format, buffer.getLength());
        AudioSystem.write(input, AudioFileFormat.Type.WAVE, destination);

    }

}
