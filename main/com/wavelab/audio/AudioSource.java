package com.wavelab.audio;

public class AudioSource {
    private AudioBuffer buffer;
    private AudioFile file;

    public AudioSource(AudioBuffer buffer , AudioFile file){
        if (buffer == null || file == null) {throw new IllegalArgumentException("Invalid Input");}
        else{
            this.buffer = buffer;
            this.file = file;
        }
    }

    public AudioBuffer getBuffer() {
        return buffer;
    }

    public AudioFile getFile(){
        return file;
    }
}
