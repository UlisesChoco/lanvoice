import javax.sound.sampled.LineUnavailableException;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class UDPServer extends Thread {
    private final DatagramSocket socket;
    private final byte[] buffer;
    private boolean running;

    private final Audio audio;

    public UDPServer(int port, Audio audio) throws Exception {
        this.socket = new DatagramSocket(port);
        this.audio = audio;
        this.buffer = new byte[audio.getBufferSize()];
        this.running = true;
    }

    @Override
    public void run() {
        while(running) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            try {
                socket.receive(packet);
            } catch (IOException e) {
                if (running) e.printStackTrace();
                continue;
            }

            byte[] receivedData = new byte[packet.getLength()];
            System.arraycopy(packet.getData(), 0, receivedData, 0, packet.getLength());

            try {
                audio.playAudio(receivedData);
            } catch (LineUnavailableException e) {
                //todo: improve error handling
                e.printStackTrace();
            }
        }
    }

    public void close() {
        running = false;
        if(socket != null && !socket.isClosed()) socket.close();
    }
}
