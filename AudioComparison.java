package com.wavelab.audio;

public class AudioComparison{

	private AudioBuffer original,processed;
	
	public AudioBuffer getOriginal(){

	return original;
	}
	public AudioBuffer getProcessed(){

	return processed;
	}

	public AudioComparison(AudioBuffer original, AudioBuffer processed){
	
	if(original==null || processed==null){
	throw new IllegalArgumentException("the processed and original audios cant be null gng");}
	this.original = original;
	this.processed = processed;
	}
	
	private float peak(AudioBuffer buffer){
	
	float max = 0;
	for (int frame = 0; frame < buffer.getLength(); frame++) {
    		for (int channel = 0; channel < buffer.getChannels();channel++) {
        		float s = buffer.getSample(frame, channel);	
			float a	= Math.abs(s);
			if(a>max){max = a;}
			}
		}
		return max;
        }
	public float getPeakOriginal(){return peak(original);}
	public float getPeakProcessed(){return peak(processed);}

	public float getAverageDifference(){
    	
	int frames = Math.min(original.getLength(), processed.getLength());
    	int channels = Math.min(original.getChannels(), processed.getChannels());
    	if (frames == 0 || channels == 0) { return 0; }

    	double total = 0;
    	for (int frame = 0; frame < frames; frame++) {
        	for (int channel = 0; channel < channels; channel++) {
            		float o = original.getSample(frame, channel);
            		float p = processed.getSample(frame, channel);       
            		total = total + Math.abs(p - o);
        		}
    		}
    		return (float) (total / (frames * channels));
	}
}