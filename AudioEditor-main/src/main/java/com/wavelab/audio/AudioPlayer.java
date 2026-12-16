
package com.wavelab.audio;

import java.io.ByteArrayOutputStream;
import javax.sound.sampled.*;

public class AudioPlayer {

    private AudioBuffer buffer;
    private SourceDataLine line;

    private volatile boolean isPlaying;
    private volatile boolean pauseRequested;
    private volatile boolean stopRequested;

    private volatile int currentFrame;
    private Thread playbackThread;

    public void load(AudioBuffer buffer) {

        if (buffer == null) {
            throw new IllegalArgumentException("Invalid Input");
        }

        stop();

        this.buffer = buffer;
        currentFrame = 0;
        isPlaying = false;
        pauseRequested = false;
        stopRequested = false;
    }

    public synchronized void play() {

        if (buffer == null) {
            throw new IllegalArgumentException("Invalid Input");
        }

        if (playbackThread != null && playbackThread.isAlive()) {
            if (pauseRequested) {
                pauseRequested = false;

                synchronized (this) {
                    notifyAll();
                }

                if (line != null) {
                    line.start();
                }
            }
            return;
        }

        if (currentFrame >= buffer.getLength()) {
            currentFrame = 0;
        }

        stopRequested = false;
        pauseRequested = false;

        playbackThread = new Thread(() -> {

            AudioFormat format = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    buffer.getSampleRate(),
                    16,
                    buffer.getChannels(),
                    buffer.getChannels() * 2,
                    buffer.getSampleRate(),
                    false
            );

            try {

                DataLine.Info info = new DataLine.Info(
                        SourceDataLine.class, format
                );

                SourceDataLine playbackLine =
                        (SourceDataLine) AudioSystem.getLine(info);

                line = playbackLine;

                playbackLine.open(format);
                playbackLine.start();

                isPlaying = true;

                int chunkSize = 1024;

                while (currentFrame < buffer.getLength()
                        && !stopRequested) {

                    synchronized (this) {
                        while (pauseRequested && !stopRequested) {
                            isPlaying = false;
                            wait();
                        }
                    }

                    if (stopRequested) {
                        break;
                    }

                    isPlaying = true;

                    if (stopRequested) {
                        break;
                    }

                    int start = currentFrame;

                    int end = Math.min(
                            start + chunkSize,
                            buffer.getLength()
                    );

                    ByteArrayOutputStream out =
                            new ByteArrayOutputStream();

                    for (int i = start; i < end; i++) {

                        for (int j = 0;
                             j < buffer.getChannels(); j++) {

                            float sample =
                                    buffer.getSample(i, j);

                            int pcm = (int) Math.round(
                                    sample * 32768
                            );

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

                    byte[] audioBytes = out.toByteArray();

                    int offset = 0;

                    while (offset < audioBytes.length
                            && !stopRequested
                            && !pauseRequested) {

                        offset += playbackLine.write(
                                audioBytes,
                                offset,
                                audioBytes.length - offset
                        );
                    }

                    if (offset == audioBytes.length) {
                        currentFrame = end;
                    }
                }

                if (!stopRequested) {
                    playbackLine.drain();
                }

            } catch (LineUnavailableException e) {

                System.out.println("Line Unavailable");

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            } finally {

                isPlaying = false;

                if (line != null) {
                    line.stop();
                    line.flush();
                    line.close();
                    line = null;
                }

                if (stopRequested) {
                    currentFrame = 0;
                }

            }

        });

        playbackThread.setDaemon(true);
        playbackThread.start();
    }

    public synchronized void pause() {

        if (playbackThread != null
                && playbackThread.isAlive()
                && !pauseRequested) {

            pauseRequested = true;

            if (line != null) {
                line.stop();
            }
        }
    }

    public synchronized void stop() {

        stopRequested = true;
        pauseRequested = false;

        notifyAll();

        if (line != null) {
            line.stop();
            line.flush();
        }

        if (playbackThread != null
                && playbackThread.isAlive()) {

            playbackThread.interrupt();

        }

        currentFrame = 0;
        isPlaying = false;
    }

    public synchronized void setPosition(int frames) {

        if (buffer == null) {
            throw new IllegalStateException("No Audio Loaded");
        }

        if (frames < 0 || frames > buffer.getLength()) {
            throw new IllegalArgumentException("Invalid Position");
        }

        currentFrame = frames;
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public int getCurrentFrame() {

        if (buffer == null) {
            throw new IllegalStateException("No Audio Loaded");
        }

        return currentFrame;
    }

    public int getFrames() {

        if (buffer == null) {
            throw new IllegalStateException("No Audio Loaded");
        }

        return buffer.getLength();
    }

    public int getSampleRate() {

        if (buffer == null) {
            throw new IllegalStateException("No Audio Loaded");
        }

        return buffer.getSampleRate();
    }
}
