package client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

import util.ByteUtils;
import util.ProjectPack;

public class ClientWriteThread extends Thread {
	private int cameraID;

	private SharedConnectionData connectionMonitor;
	private ClientSharedData frameMonitor;
	private byte[] buffer;
	
	private byte oldState = Byte.MIN_VALUE;

	public ClientWriteThread(SharedConnectionData conMon, ClientSharedData frameMon, int cameraID) {
		this.cameraID = cameraID;
		
		connectionMonitor = conMon;
		frameMonitor = frameMon;
		buffer = new byte[ProjectPack.HEADER_SIZE];
	}

	// Send packages of random size to an active connection.
	public void run() {
		while (!connectionMonitor.isShutdown()) {
			try {
				System.out.println("ClientWrite Looping");
				// Blocking wait for connection
				connectionMonitor.waitUntilActive();

				Socket socket = connectionMonitor.getSocket();
				OutputStream os = socket.getOutputStream();

				// Send data packages of different sizes
				while (true) {
					frameMonitor.waitUntilVideoStateChanged(cameraID);
					System.out.println("SENDING STATE");
					
					byte state = frameMonitor.getVideoState();
					
					int size = ProjectPack.pack(buffer, 0, ByteUtils.longToBytes(0), state);

					// Send package
					os.write(buffer, 0, size);

					// Flush data
					os.flush();

					// "Fake" work done before sending next package
//					Thread.sleep(2000);
				}
			} catch (IOException e) {
				// Something happened with the connection
				//
				// Example: the connection is closed on the client side, but
				// the server is still trying to read data.
				connectionMonitor.setActive(false);
				System.out.println("No connection on client side");
			} catch (InterruptedException e) {
				// Interrupt means shutdown
				connectionMonitor.shutdown();
				break;
			} catch (NullPointerException e) {
				connectionMonitor.shutdown();
				System.out.println("Null pointer exception, assuming shutdown");
			}
		}

		System.out.println("Exiting ClientWriteThread");
	}
}