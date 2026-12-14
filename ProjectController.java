package com.wavelab.audio;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class ProjectController {

    private AudioProject project;

    public void importAudio(String path) {

        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid audio path.");
        }

        AudioImporter importer = new AudioImporter();
        AudioBuffer buffer = importer.importAudio(path);

        File audio = new File(path);
        AudioFile file = new AudioFile(audio.getName(), path);

        project = new AudioProject(file, buffer);
    }

    public void applyEffect(AudioEffect effect) {

        if (project == null) {
            throw new IllegalArgumentException("Import audio first.");
        }

        project.applyEffect(effect);
    }

    public void exportAudio() {

        if (project == null) {
            throw new IllegalArgumentException("Import audio first.");
        }

        Scanner input = new Scanner(System.in);

        System.out.print("Enter path to save edited audio: ");
        String path = input.nextLine();

        AudioExporter exporter = new AudioExporter();

        try {
            exporter.exportAudio(project.getProcessed(), path);
            System.out.println("Audio exported successfully.");
        }
        catch (IOException e) {
            System.out.println("Error exporting audio.");
        }
    }
}
