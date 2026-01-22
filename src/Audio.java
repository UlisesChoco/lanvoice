import javax.sound.sampled.*;

public class Audio {
    private static final int BUFFER_DURATION_MS = 30; //adjust as needed d: higher ms = worse latency but fewer packets

    private final AudioFormat format;
    private final int bufferSize;

    private TargetDataLine microphone;
    private SourceDataLine speaker;
    private boolean microphoneOpen = false;
    private boolean speakerOpen = false;

    public Audio(AudioFormat format) {
        this.format = format;
        int bytesPerSecond = (int) (format.getSampleRate()
                * (format.getSampleSizeInBits() / 8)
                * format.getChannels());
        this.bufferSize = (bytesPerSecond * BUFFER_DURATION_MS) / 1000;
    }

    public int getBufferSize() {
        return bufferSize;
    }

    private void openMicrophone() throws LineUnavailableException {
        if (!microphoneOpen) {
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
            this.microphone = (TargetDataLine) AudioSystem.getLine(info);
            microphone.open(format);
            microphone.start();
            microphoneOpen = true;
        }
    }

    private void openSpeaker() throws LineUnavailableException {
        if (!speakerOpen) {
            DataLine.Info dataLineInfo = new DataLine.Info(SourceDataLine.class, format);
            speaker = (SourceDataLine) AudioSystem.getLine(dataLineInfo);
            speaker.open(format);
            speaker.start();
            speakerOpen = true;
        }
    }

    public byte[] recordAudio() throws LineUnavailableException {
        openMicrophone();
        byte[] data = new byte[bufferSize];
        microphone.read(data, 0, bufferSize);
        return data;
    }

    public void playAudio(byte[] audioData) throws LineUnavailableException {
        openSpeaker();
        speaker.write(audioData, 0, audioData.length);
    }

    public void closeMicrophone() {
        if (microphoneOpen && microphone != null) {
            microphone.stop();
            microphone.close();
            microphoneOpen = false;
        }
    }

    public void closeSpeaker() {
        if (speakerOpen && speaker != null) {
            speaker.drain();
            speaker.stop();
            speaker.close();
            speakerOpen = false;
        }
    }

    public void close() {
        closeMicrophone();
        closeSpeaker();
    }
}
