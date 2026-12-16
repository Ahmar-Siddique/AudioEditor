package com.wavelab.audio;
public class AudioFile {
    private String fileName;
    private String filePath;

    public AudioFile(String fileName, String filePath) {
        if (fileName == null || fileName == "") {
            throw new IllegalArgumentException("Invalid File Name");
        }
        if (filePath == null || filePath == "") {
            throw new IllegalArgumentException("Invalid File Path");
        }
        this.fileName = fileName;
        this.filePath = filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

}
