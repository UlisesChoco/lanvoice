import javax.sound.sampled.AudioFormat;

public class Main {
    private static final String DEFAULT_REMOTE_ADDRESS = "localhost";
    private static final int DEFAULT_REMOTE_PORT = 50005;
    private static final int DEFAULT_LOCAL_PORT = 50005;

    public static void main(String[] args) {
        try {
            if(args.length > 3 || (args.length == 1 && args[0].equalsIgnoreCase("--help"))) {
                System.out.println("Usage: java -jar LanVoice.jar [remoteAddress] [remotePort] [localPort]");
                System.out.println("Defaults: remoteAddress="+DEFAULT_REMOTE_ADDRESS+", remotePort="+DEFAULT_REMOTE_PORT+", localPort="+DEFAULT_LOCAL_PORT);
                return;
            }

            String remoteAddress = (args.length >= 1) ? args[0] : DEFAULT_REMOTE_ADDRESS;
            int remotePort = (args.length >= 2) ? Integer.parseInt(args[1]) : DEFAULT_REMOTE_PORT;
            int localPort = (args.length >= 3) ? Integer.parseInt(args[2]) : DEFAULT_LOCAL_PORT;

            System.out.println("Sending audio to: " + remoteAddress + ":" + remotePort);
            System.out.println("Listening on port: " + localPort);
            System.out.println("Press CTRL+C to exit, or close the terminal");

            float sampleRate = 16000.0f;
            int sampleSizeInBits = 16;
            int channels = 1;
            boolean signed = true;
            boolean bigEndian = false;
            AudioFormat format = new AudioFormat(
                    sampleRate, sampleSizeInBits, channels, signed, bigEndian
            );

            Audio audioRecorder = new Audio(format);
            Audio audioPlayer = new Audio(format);

            UDPServer server = new UDPServer(localPort, audioPlayer);
            server.start();

            UDPClient client = new UDPClient(remoteAddress, remotePort, audioRecorder);
            while (client.isRunning()) client.sendPacket();

            server.close();
            client.close();
            audioRecorder.close();
            audioPlayer.close();
        } catch (Exception e) {
            //todo: improve error handling
            e.printStackTrace();
        }

    }
}