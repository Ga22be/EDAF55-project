package client;

import java.io.IOException;
import java.io.InputStream;

import javafx.application.Platform;
import util.BadChecksumException;
import util.MovementLabel;
import util.PacketMetadata;
import util.ProjectPack;

// Receive data from an active connection.
public class ClientReadThread extends Thread {
	private MovementLabel movementLabel;
	private int cameraID;

	private ClientSharedConnectionData connectionMonitor;
	private ClientSharedData frameMonitor;
	private byte[] header_buffer;
	private byte[] buffer;

	public ClientReadThread(ClientSharedConnectionData conMon, ClientSharedData frameMon, MovementLabel mLabel,
			int cameraID) {
		this.cameraID = cameraID;

		connectionMonitor = conMon;
		frameMonitor = frameMon;
		header_buffer = new byte[ProjectPack.HEADER_SIZE];

		movementLabel = mLabel;
	}

	// Receive and handle frame data from camera
	public void run() {
		while (!connectionMonitor.isShutdown()) {
			try {
				connectionMonitor.waitUntilActive();

				InputStream is = null; 
				if (!connectionMonitor.isShutdown())
					is = connectionMonitor.getSocket().getInputStream();

				// Receive data packages of different sizes
				while (true && !connectionMonitor.isShutdown()) {
					// Read header
					int size = ProjectPack.HEADER_SIZE;
					int n = 0;
					while ((n = is.read(header_buffer, n, size)) > 0) {
						size -= n;
					}
					if (size != 0)
						break;

					// Read header
					PacketMetadata packetMetadata = ProjectPack.unpackHeader(header_buffer);

					// Read payload
					if (packetMetadata.payload_length > 0) {
						size = packetMetadata.payload_length;
						n = 0;
						buffer = new byte[ProjectPack.HEADER_SIZE + packetMetadata.payload_length];
						System.arraycopy(header_buffer, 0, buffer, 0, ProjectPack.HEADER_SIZE);
						while ((n = is.read(buffer, n + ProjectPack.HEADER_SIZE, size)) > 0) {
							size -= n;
						}
						if (size != 0)
							break;

						
						try {
							byte[] frame = ProjectPack.unpackPayloadAndVerifyChecksum(buffer);
							frameMonitor.frameArrived(frame, packetMetadata.timestamp, cameraID);
						} catch (BadChecksumException e) {
							e.printStackTrace();
							System.out.println("Frame had corrupt payload data");
						}
					} else {
						System.out.println("-----Client received control message-----");
					}

					byte state = frameMonitor.getVideoState();
					// This means we are in "auto" state
					if ((state == ProjectPack.STATE_IDLE) || (state == ProjectPack.STATE_MOVIE)) {
						// If client is in IDLE and the incoming message states MOVIE state 
						if ((state == ProjectPack.STATE_IDLE) && (packetMetadata.state == ProjectPack.STATE_MOVIE)) {
							frameMonitor.setVideoState(packetMetadata.state);
							Platform.runLater(() -> movementLabel.flashMovement());
						}
					}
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