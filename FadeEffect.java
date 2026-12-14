package com.wavelab.audio;
public class FadeEffect implements AudioEffect {
	private boolean fadeIn;

	public FadeEffect(boolean fadeIn) {
		this.fadeIn = fadeIn;
	}

	@Override
	public AudioBuffer process(AudioBuffer buffer) {
		if (buffer == null) {
			throw new IllegalArgumentException("AudioBuffer cannot be null.");
		}
		int frames = buffer.getLength();
		int channels = buffer.getChannels();
		int sampleRate = buffer.getSampleRate();
		AudioBuffer processedBuffer = buffer.copy();
		if (frames == 1) {
			return processedBuffer;
		}
		for (int frame = 0; frame < frames; frame++) {
			float gain;
			if (fadeIn) {
				gain = (float) frame / (frames - 1);
			} else {
				gain = 1.0f - (float) frame / (frames - 1);
			}
			for (int channel = 0; channel < channels; channel++) {
				float sample = buffer.getSample(frame, channel);
				float processedSample = sample * gain;
				processedBuffer.setSample(frame, channel, processedSample);
			}
		}
		return processedBuffer;
	}

	public void setFadeIn(boolean fadeIn) {
		this.fadeIn = fadeIn;
	}

	public boolean isFadeIn() {
		return fadeIn;
	}
}
