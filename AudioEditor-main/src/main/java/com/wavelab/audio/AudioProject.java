package com.wavelab.audio;
import java.util.ArrayList;
import java.util.List;

public class AudioProject {

	private AudioFile file;
	private AudioBuffer original, processed;
	private List<AudioEffect> effects;

	public AudioBuffer getOriginal() {
		return original.copy();
	}

	public AudioBuffer getProcessed() {
		return processed;
	}

	public AudioFile getFile() {
		return file;
	}

	public int getEffectCount() {
		return effects.size();
	}

	public AudioProject(AudioFile file, AudioBuffer buffer) {

		this.file = file;
		original = buffer.copy();
		processed = buffer.copy();
		this.effects = new ArrayList<>();
	}

	public void applyEffect(AudioEffect effect) {

		if (effect == null) {
			throw new IllegalArgumentException("Apply atleast one effect gng");
		}
		processed = effect.process(processed);
		effects.add(effect);
	}

	public void reset() {

		processed = original.copy();
		effects.clear();

	}

	public List<AudioEffect> getEffects() {
		return new ArrayList<>(effects);
	}

}
