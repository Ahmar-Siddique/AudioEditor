package com.wavelab.audio;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class AudioEditorTest {

    public static void check(String name, boolean passed) {
        if (passed) {
            System.out.println("PASSED: " + name);
        } else {
            System.out.println("FAILED: " + name);
        }
    }

    public static void main(String[] args) {

        try {
            String audioPath = "test-audio.wav";
            String controllerExportPath = "controller-export.wav";
            String projectPath = "test-project.wproj";

            // AudioBuffer
            float[] samples = {0.2f, 0.4f, 0.6f, 1.0f};
            AudioBuffer buffer = new AudioBuffer(samples, 1, 44100);

            check("AudioBuffer length", buffer.getLength() == 4);
            check("AudioBuffer channels", buffer.getChannels() == 1);
            check("AudioBuffer sample rate", buffer.getSampleRate() == 44100);
            check("AudioBuffer getSample", Math.abs(buffer.getSample(1, 0) - 0.4f) < 0.001f);

            AudioBuffer copiedBuffer = buffer.copy();
            copiedBuffer.setSample(0, 0, 0.9f);
            check("AudioBuffer copy", Math.abs(buffer.getSample(0, 0) - 0.2f) < 0.001f);

            // AudioFile
            AudioFile audioFile = new AudioFile("test-audio.wav", audioPath);
            check("AudioFile name", audioFile.getFileName().equals("test-audio.wav"));
            check("AudioFile path", audioFile.getFilePath().equals(audioPath));

            // VolumeEffect
            VolumeEffect volume = new VolumeEffect(0.5);
            AudioBuffer volumeResult = volume.process(buffer);
            check("VolumeEffect", Math.abs(volumeResult.getSample(0, 0) - 0.1f) < 0.001f);
            check("VolumeEffect gain getter", volume.getGain() == 0.5);

            // EchoEffect
            EchoEffect echo = new EchoEffect(1.0 / 44100.0, 0.5);
            AudioBuffer echoResult = echo.process(buffer);
            check("EchoEffect", Math.abs(echoResult.getSample(1, 0) - 0.5f) < 0.01f);

            // FadeEffect
            FadeEffect fade = new FadeEffect(true);
            AudioBuffer fadeResult = fade.process(buffer);
            check("FadeEffect fade in", Math.abs(fadeResult.getSample(0, 0)) < 0.001f
                    && Math.abs(fadeResult.getSample(3, 0) - 1.0f) < 0.001f);
            check("FadeEffect getter", fade.isFadeIn());

            // EffectChain
            EffectChain chain = new EffectChain();
            chain.addEffect(volume);
            AudioBuffer chainResult = chain.process(buffer);
            check("EffectChain add and process", Math.abs(chainResult.getSample(0, 0) - 0.1f) < 0.001f);
            chain.removeEffect(volume);
            check("EffectChain remove", Math.abs(chain.process(buffer).getSample(0, 0) - 0.2f) < 0.001f);

            // AudioEditor
            AudioEditor editor = new AudioEditor();
            AudioBuffer trimmed = editor.trim(buffer, 1, 3);
            check("AudioEditor trim", trimmed.getLength() == 2
                    && Math.abs(trimmed.getSample(0, 0) - 0.4f) < 0.001f);

            AudioBuffer[] split = editor.split(buffer, 2);
            check("AudioEditor split", split[0].getLength() == 2 && split[1].getLength() == 2);

            AudioBuffer merged = editor.merge(split[0], split[1]);
            check("AudioEditor merge", merged.getLength() == 4
                    && Math.abs(merged.getSample(3, 0) - 1.0f) < 0.001f);

            // AudioProject
            AudioProject project = new AudioProject(audioFile, buffer);
            project.applyEffect(volume);
            check("AudioProject applyEffect", project.getEffectCount() == 1);
            check("AudioProject processed audio", Math.abs(project.getProcessed().getSample(0, 0) - 0.1f) < 0.001f);
            project.reset();
            check("AudioProject reset", project.getEffectCount() == 0
                    && Math.abs(project.getProcessed().getSample(0, 0) - 0.2f) < 0.001f);

            // AudioComparison
            AudioComparison comparison = new AudioComparison(buffer, volumeResult);
            check("AudioComparison original peak", Math.abs(comparison.getPeakOriginal() - 1.0f) < 0.001f);
            check("AudioComparison processed peak", Math.abs(comparison.getPeakProcessed() - 0.5f) < 0.001f);
            check("AudioComparison average difference", comparison.getAverageDifference() > 0);

            // QualityInspector
            QualityInspector inspector = new QualityInspector(buffer);
            check("QualityInspector peak", Math.abs(inspector.getPeak() - 1.0f) < 0.001f);
            check("QualityInspector clipped samples", inspector.countClippedSamples() == 1);
            check("QualityInspector clipping", inspector.isClipping());
            check("QualityInspector silent check", !inspector.isSilent());

            // SelectionTool
            SelectionTool selection = new SelectionTool();
            selection.setRange(1, 3, buffer.getLength());
            check("SelectionTool range", selection.hasSelection()
                    && selection.getStart() == 1 && selection.getEnd() == 3);
            check("SelectionTool length", selection.selectionLength() == 2);
            check("SelectionTool contains index", selection.containSelection(2));
            selection.clear();
            check("SelectionTool clear", !selection.hasSelection());

            // AudioExporter and AudioImporter
            AudioExporter exporter = new AudioExporter();
            exporter.exportAudio(buffer, audioPath);
            check("AudioExporter creates WAV", Files.exists(Paths.get(audioPath)));

            AudioImporter importer = new AudioImporter();
            AudioBuffer imported = importer.importAudio(audioPath);
            check("AudioImporter reads WAV", imported.getLength() == buffer.getLength()
                    && imported.getChannels() == buffer.getChannels());

            // ProjectController: import, apply effect and export
            ProjectController controller = new ProjectController();
            controller.importAudio(audioPath);
            controller.applyEffect(new VolumeEffect(0.5));

            System.out.println("When asked, enter this output path: " + controllerExportPath);
            controller.exportAudio();
            check("ProjectController export", Files.exists(Paths.get(controllerExportPath)));

            // ProjectManager: test its public openProject method
            List<String> projectLines = new ArrayList<>();
            projectLines.add(audioPath);
            projectLines.add("VOLUME 0.5");
            projectLines.add("ECHO " + (1.0 / 44100.0) + " 0.5");
            projectLines.add("FADE true");
            Files.write(Paths.get(projectPath), projectLines);

            ProjectManager manager = new ProjectManager();
            AudioProject openedProject = manager.openProject(projectPath);
            check("ProjectManager openProject", openedProject.getEffectCount() == 3);

            System.out.println("\nTesting finished. Check for any FAILED lines above.");
            System.out.println("Test files created: " + audioPath + ", " + controllerExportPath + ", " + projectPath);

        } catch (Exception e) {
            System.out.println("TEST STOPPED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
