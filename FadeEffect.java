public class FadeEffect implements AudioEffect{
	
	private boolean fadeIn;
	
	public FadeEffect(boolean fadeIn){
		this.fadeIn=fadeIn;
	

		}
	@Override
	public String getName(){
		return fadeIn ? "Fade In ":"Fade out";

	}

	@Override
	public AudioBuffer apply(AudioBuffer buffer){
		int length = buffer.getLength();
		float[] processedSamples = new float[length];
		for (int i=0;i<length;i++){
			float gain;
			if (fadeIn){gain = (float)i/(length-1); }
			else(gain = 1.0f - (float)i/(length-1); )
			processedSamples[i]= buffer.getSample(i)* gain;

		}
	
		return new AudioBuffer(processedSamples,,buffer.getChannels());


	}









}