package server;

import java.io.IOException;
import java.io.InputStream;

import util.PacketMetadata;
import util.ProjectPack;

// Receive data from an active connection.
public class ServerReadThread extends Thread {

	private ServerSharedData monitor;
	private byte[] header_buffer;

	public ServerReadThread(ServerSharedData mon) {
		monitor = mon;
		header_buffer = new byte[ProjectPack.HEADER_SIZE];
	}

	// Read control packets from client
	public void run() {
		while (!monitor.isShutdown()) {
			try {
				monitor.waitUntilActive();

				System.out.println("Control reader is active");
				InputStream is = null;
				if(!monitor.isShutdown())
					is = monitor.getSocket().getInputStream();

				// Receive data packages of different sizes
				while (true && !monitor.isShutdown()) {
					// Read header
					int size = ProjectPack.HEADER_SIZE;
					int n = 0;
					while ((n = is.read(header_buffer, n, size)) > 0) {
						size -= n;
					}
					if (size != 0) {
						System.out.println(size + " not zero, breaking");
						monitor.setActive(false);
						break;
					}
					
					// Read header
					PacketMetadata packetMetadata = ProjectPack.unpackHeader(header_buffer);
					System.out.println("-----SERVER RECIVED STATE CHANGE------");
					monitor.setState(packetMetadata.state);
					monitor.resetCounter();

				}
			} catch (IOException e) {
				// Something happened with the connection
				//
				// Example: the connection is closed on the client side, but
				// the server is still trying to read data.
				monitor.setActive(false);
				System.out.println("No connection on server reader side");
			} catch (InterruptedException e) {
				// Interrupt means shutdown
				monitor.shutdown();
				break;
			}
		}

		// No resources to dispose since this is the responsibility
		// of the shutdown thread.
		System.out.println("Exiting ServerReadThread");
	}
}