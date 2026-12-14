package com.wavelab.audio;
public class VolumeEffect implements AudioEffect {
	private double gain;

	public VolumeEffect(double gain) {
		setGain(gain);
	}

	@Override
	public AudioBuffer process(AudioBuffer buffer) {
		if (buffer == null) {
			throw new IllegalArgumentException("Audiobuffer cannot be null");
		}
		AudioBuffer processedBuffer = buffer.copy();
		int frames = processedBuffer.getLength();
		int channels = processedBuffer.getChannels();
		for (int frame = 0; frame < frames; frame++) {
			for (int channel = 0; channel < channels; channel++) {
				float sample = processedBuffer.getSample(frame, channel);
				double amplifiedSample = sample * gain;
				float clippedSample = (float) Math.min(1.0, Math.max(-1.0, amplifiedSample));
				processedBuffer.setSample(frame, channel, clippedSample);
			}
		}
		return processedBuffer;
	}

	public void setGain(double gain) {
		if (gain < 0 || !Double.isFinite(gain)) {
			throw new IllegalArgumentException("Gain must be non-negative and finite.");
		}
		this.gain = gain;
	}

	public double getGain() {
		return gain;
	}

}
