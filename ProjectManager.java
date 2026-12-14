package com.wavelab.audio;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ProjectManager {

    private AudioProject createProject() {

        Scanner input = new Scanner(System.in);

        System.out.print("Enter audio file path: ");
        String path = input.nextLine();

        AudioImporter importer = new AudioImporter();
        AudioBuffer buffer = importer.importAudio(path);

        File audio = new File(path);
        AudioFile file = new AudioFile(audio.getName(), path);

        return new AudioProject(file, buffer);
    }

    private String effectToLine(AudioEffect effect) {

        if (effect instanceof VolumeEffect) {
            VolumeEffect v = (VolumeEffect) effect;
            return "VOLUME " + v.getGain();
        }

        if (effect instanceof EchoEffect) {
            EchoEffect e = (EchoEffect) effect;
            return "ECHO " + e.getDelaySeconds() + " " + e.getDecay();
        }

        if (effect instanceof FadeEffect) {
            FadeEffect f = (FadeEffect) effect;
            return "FADE " + f.isFadeIn();
        }

        throw new IllegalArgumentException("Unknown effect");
    }

    private void saveProject(AudioProject project) throws IOException {

        if (project == null) {
            throw new IllegalArgumentException("Project cannot be null.");
        }

        List<String> lines = new ArrayList<>();

        lines.add(project.getFile().getFilePath());

        for (AudioEffect e : project.getEffects()) {
            lines.add(effectToLine(e));
        }

        String path = project.getFile().getFilePath() + ".wproj";

        Files.write(Paths.get(path), lines);
    }

    public AudioProject openProject(String path) throws IOException {

        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid path");
        }

        List<String> lines = Files.readAllLines(Paths.get(path));

        String audioPath = lines.get(0);

        AudioImporter importer = new AudioImporter();
        AudioBuffer buffer = importer.importAudio(audioPath);

        File audio = new File(audioPath);
        AudioFile file = new AudioFile(audio.getName(), audioPath);

        AudioProject project = new AudioProject(file, buffer);

        for (int i = 1; i < lines.size(); i++) {

            String[] parts = lines.get(i).split(" ");

            if (parts[0].equals("VOLUME")) {
                project.applyEffect(
                    new VolumeEffect(Double.parseDouble(parts[1]))
                );
            }

            else if (parts[0].equals("ECHO")) {
                project.applyEffect(
                    new EchoEffect(
                        Double.parseDouble(parts[1]),
                        Double.parseDouble(parts[2])
                    )
                );
            }

            else if (parts[0].equals("FADE")) {
                project.applyEffect(
                    new FadeEffect(Boolean.parseBoolean(parts[1]))
                );
            }
        }

        return project;
    }
}