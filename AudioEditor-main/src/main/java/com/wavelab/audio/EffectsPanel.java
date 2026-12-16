package com.wavelab.audio;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class EffectsPanel extends VBox {
    private ComboBox<String> effectSelector;
    private VBox parameterContainer;
    private ListView<String> effectList;
    private Button addButton;
    private Button removeButton;
    private Button applyButton;
    private Slider volumeSlider;
    private TextField delayField, decayField;
    private EffectChain effectChain;
    private List<AudioEffect> panelEffects;

    public EffectsPanel() {
        effectChain = new EffectChain();
        panelEffects = new ArrayList<>();
        effectSelector = new ComboBox<>();
        effectSelector.getItems().addAll("Volume", "Echo", "Fade In", "Fade Out");
        effectSelector.getSelectionModel().selectFirst();
        parameterContainer = new VBox();
        effectList = new ListView<>();
        addButton = new Button("Add Effect");
        removeButton = new Button("Remove Selected");
        applyButton = new Button("Apply Effects");
        getChildren().addAll(new Label("Select Effect"), effectSelector, new Label("Effect Settings"),
                parameterContainer, addButton, new Label("Applied Effects"), effectList, removeButton, applyButton);
        updateParameters();
        effectSelector.setOnAction(e -> updateParameters());
        addButton.setOnAction(e -> addSelectedEffect());
        removeButton.setOnAction(e -> removeSelectedEffect());
    }

    private void updateParameters() {
        parameterContainer.getChildren().clear();
        String selected = effectSelector.getValue();
        if ("Volume".equals(selected)) {
            volumeSlider = new Slider(0, 2, 1);
            parameterContainer.getChildren().addAll(new Label("Gain"), volumeSlider);
        } else if ("Echo".equals(selected)) {
            delayField = new TextField("0.5");
            decayField = new TextField("0.5");
            parameterContainer.getChildren().addAll(new Label("Delay (seconds)"), delayField,
                    new Label("Decay (0 to 1)"), decayField);
        }
    }

    private void addSelectedEffect() {
        String selected = effectSelector.getValue();
        if (selected == null)
            return;
        AudioEffect effect;
        String description;
        try {
            if (selected.equals("Volume")) {
                double gain = volumeSlider.getValue();
                effect = new VolumeEffect(gain);
                description = "Volume - Gain: " + gain;
            } else if (selected.equals("Echo")) {
                double delay = Double.parseDouble(delayField.getText());
                double decay = Double.parseDouble(decayField.getText());
                effect = new EchoEffect(delay, decay);
                description = "Echo - Delay: " + delay + "s, Decay: " + decay;
            } else if (selected.equals("Fade In")) {
                effect = new FadeEffect(true);
                description = "Fade In";
            } else {
                effect = new FadeEffect(false);
                description = "Fade Out";
            }
            effectChain.addEffect(effect);
            panelEffects.add(effect);
            effectList.getItems().add(description);
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid effect parameters.");
        }
    }

    private void removeSelectedEffect() {
        int index = effectList.getSelectionModel().getSelectedIndex();
        if (index == -1) {
            System.out.println("Please select an effect to remove.");
            return;
        }
        AudioEffect effect = panelEffects.remove(index);
        effectChain.removeEffect(effect);
        effectList.getItems().remove(index);
    }

    public EffectChain getEffectChain() {
        return effectChain;
    }

    public Button getApplyButton() {
        return applyButton;
    }

    public AudioBuffer processAudio(AudioBuffer input) {
        return effectChain.process(input);
    }

    public List<AudioEffect> getEffects() {
        return new ArrayList<>(panelEffects);
    }

    public void setEffects(List<AudioEffect> effects) {
        panelEffects.clear();
        effectChain = new EffectChain();
        effectList.getItems().clear();

        for (AudioEffect effect : effects) {
            panelEffects.add(effect);
            effectChain.addEffect(effect);
            effectList.getItems().add(effect.getClass().getSimpleName());
        }
    }
}