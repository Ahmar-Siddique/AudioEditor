package com.wavelab.audio;
import java.util.ArrayList;
import java.util.List;

public class EffectChain implements AudioEffect {
    private List<AudioEffect> effects;

    public EffectChain() {
        effects = new ArrayList<>();
    }

    public void addEffect(AudioEffect effect) {
        if (effect == null) {
            throw new IllegalArgumentException("Effect cannot be null.");
        }
        effects.add(effect);
    }

    public void removeEffect(AudioEffect effect) {
        if (effect == null) {
            throw new IllegalArgumentException("Effect cannot be null.");
        }
        effects.remove(effect);
    }

    @Override
    public AudioBuffer process(AudioBuffer input) {
        if (input == null) {
            throw new IllegalArgumentException("AudioBuffer cannot be null.");
        }
        AudioBuffer currentAudio = input;
        for (AudioEffect effect : effects) {
            currentAudio = effect.process(currentAudio);
        }
        return currentAudio;
    }
}
