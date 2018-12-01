package test;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

import javax.sound.midi.Synthesizer;

import util.Pack;
import util.PacketMetadata;
import util.ProjectPack;

// Receive data from an active connection.
public class TestClientReadThread extends Thread {

	private SharedConnectionData connectionMonitor;
	private TestClientSharedData frameMonitor;
	private byte[] header_buffer;
	private byte[] buffer;

	public TestClientReadThread(SharedConnectionData conMon, TestClientSharedData frameMon) {
		connectionMonitor = conMon;
		frameMonitor = frameMon;
		header_buffer = new byte[ProjectPack.HEADER_SIZE];
	}

	// Send packages of random size to active connections
	public void run() {
		while (!connectionMonitor.isShutdown()) {
			try {
				System.out.println("ClientReader waiting until active");
				connectionMonitor.waitUntilActive();
				
				System.out.println("Data reader is active");
				InputStream is = null;
				if(!connectionMonitor.isShutdown())
					is = connectionMonitor.getSocket().getInputStream();

				// Receive data packages of different sizes
				while (true && !connectionMonitor.isShutdown()) {
					// Read header
					System.out.println("Reading new packet...");
					int size = ProjectPack.HEADER_SIZE;
					int n = 0;
					while ((n = is.read(header_buffer, n, size)) > 0) {
						size -= n;
					}
					if (size != 0)
						break;
					
					// Read header
					PacketMetadata packetMetadata = ProjectPack.unpackHeader(header_buffer);
					System.out.println("Header read...");
					System.out.println("State: " + packetMetadata.state);
					System.out.println("Timestamp: " + packetMetadata.timestamp);
					System.out.println("Payload length: " + packetMetadata.payload_length);
					System.out.println("Packet length: " + (ProjectPack.HEADER_SIZE + packetMetadata.payload_length));

					// Read payload
					size = packetMetadata.payload_length;
					n = 0;
					buffer = new byte[ProjectPack.HEADER_SIZE + packetMetadata.payload_length];
					System.arraycopy(header_buffer, 0, buffer, 0, ProjectPack.HEADER_SIZE);
					while ((n = is.read(buffer, n + ProjectPack.HEADER_SIZE, size)) > 0) {
						size -= n;
						System.out.println("n: " + n + ", Size: " + size);
					}
					if (size != 0)
						break;
					System.out.println("Payload read...");

					// Unpack payload and verify integrity
					StringBuilder sb = new StringBuilder("ServerReadThread, Payload length: ");
					sb.append(Integer.toString(packetMetadata.payload_length));
					sb.append(", Buffer length: ");
					sb.append(buffer.length);
					System.out.println(sb.toString());
					byte[] frame = ProjectPack.unpackPayloadAndVerifyChecksum(buffer);
					frameMonitor.frameArrived(frame, packetMetadata.timestamp);
				}
			} catch (IOException e) {
				// Something happened with the connection
				//
				// Example: the connection is closed on the client side, but
				// the TestClient is still trying to read data.
				connectionMonitor.setActive(false);
				System.out.println("No connection on TestClient side");
			} catch (InterruptedException e) {
				// Interrupt means shutdown
				connectionMonitor.shutdown();
				break;
			}
		}

		// No resources to dispose since this is the responsibility
		// of the shutdown thread.
		System.out.println("Exiting TestClientReadThread");
	}
}