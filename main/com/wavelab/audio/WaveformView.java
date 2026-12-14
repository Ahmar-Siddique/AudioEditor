package com.wavelab.audio;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

public class WaveformView extends Canvas {

    private AudioBuffer buffer;
    private int zoomLevel = 1;
    private int viewStartFrame = 0;
    private int visibleFrames;

    public WaveformView(AudioBuffer buffer){
        super(800 , 250);
        if (buffer == null){throw new IllegalArgumentException("Invalid Input");}
        this.buffer = buffer;
        this.visibleFrames = buffer.getLength();
    }

    public void drawWaveform(){
        GraphicsContext graphic = super.getGraphicsContext2D();
        graphic.clearRect(0 ,0, 800, 250);
        graphic.strokeLine(0 , 125 , 800 , 125);

        visibleFrames = buffer.getLength() / zoomLevel;
        for(int i =0 ; i<800 ; i++){
            int startFrame = viewStartFrame + (i * visibleFrames / 800);
            int endFrame = viewStartFrame + ( (i+1) * visibleFrames / 800 );
            float minAmplitude = 1;
            float maxAmplitude = -1;
            for(int j = startFrame ; j<endFrame ; j++) {
                for (int k = 0; k < buffer.getChannels(); k++) {
                    if(buffer.getSample(j,k) > maxAmplitude) {maxAmplitude = buffer.getSample(j,k);}
                    if(buffer.getSample(j,k) < minAmplitude) {minAmplitude = buffer.getSample(j,k);}
                }
            }
            minAmplitude = 125 -(minAmplitude * 125);
            maxAmplitude = 125 - (maxAmplitude * 125);
            graphic.strokeLine(i , maxAmplitude , i , minAmplitude);
        }

        }

    public void setZoomLevel(int zoomLevel){
        if(zoomLevel<1) {throw new IllegalArgumentException("Invalid Input");}
        this.zoomLevel = zoomLevel;
        visibleFrames = buffer.getLength() / zoomLevel;
        viewStartFrame = 0;
        drawWaveform();
    }
    }


