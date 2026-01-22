import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDPClient {
    private DatagramSocket socket;
    private InetAddress address;
    private int port;
    private Audio audio;
    private boolean running;

    public UDPClient(String address, int port, Audio audio) throws Exception {
        this.socket = new DatagramSocket();
        this.address = InetAddress.getByName(address);
        this.port = port;
        this.audio = audio;
        this.running = true;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void sendPacket() {
        try {
            byte[] buffer = audio.recordAudio();
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, port);
            socket.send(packet);
        } catch (Exception e) {
            //todo: improve error handling
            e.printStackTrace();
            this.running = false;
        }
    }

    public void close() {
        if(socket != null && !socket.isClosed()) socket.close();
    }
}
