
public class VolumeEffect implements AudioEffect {
	private float gain;
	public VolumeEffect(float gain) {
	this.gain = gain;
	}

	@Override
	public String getName() {
		return "Volume";
	}

	@Override
	public AudioBuffer apply(AudioBuffer buffer) {
		float[] processedSamples = new float[buffer.getLength()];
		for (int i=0; i<buffer.getLength();i++) {
		float sample = buffer.getSample(i);
		processedSamples[i] = sample * gain;
				}

		return new AudioBuffer (processedSamples ,buffer.getChannels(), buffer.getSampleRate() );
			}

	public void setGain(float gain){
		this.gain = gain;
		}

	public float getGain() {
		return gain;
		}


}
