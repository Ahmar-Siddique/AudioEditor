package com.wavelab.audio;

public class QualityInspector {

	private AudioBuffer buffer;
	private static final float CLIP_MAX = 0.99f;
	private static final float SILENCE_MAX = 0.001f;

	public QualityInspector(AudioBuffer buffer) {

		if (buffer == null) {
			throw new IllegalArgumentException("the buffer cant be null gng");
		}
		this.buffer = buffer;
	}

	public int countClippedSamples() {
		int count = 0;
		for (int frame = 0; frame < buffer.getLength(); frame++) {
			for (int channel = 0; channel < buffer.getChannels(); channel++) {
				float s = buffer.getSample(frame, channel);
				if (Math.abs(s) >= CLIP_MAX) {
					count++;
				}
			}
		}
		return count;
	}

	public float getPeak() {

		float max = 0;
		for (int frame = 0; frame < buffer.getLength(); frame++) {
			for (int channel = 0; channel < buffer.getChannels(); channel++) {
				float s = buffer.getSample(frame, channel);
				float a = Math.abs(s);
				if (a > max) {
					max = a;
				}
			}
		}
		return max;
	}

	public float getClippedPercentage() {

		float total = buffer.getLength() * buffer.getChannels();
		if (total == 0) {
			return 0;
		} else {
			return countClippedSamples() * 100f / total;
		}

	}

	public boolean isClipping() {
		return countClippedSamples() > 0;
	}

	public boolean isSilent() {
		return getPeak() < SILENCE_MAX;
	}

}
