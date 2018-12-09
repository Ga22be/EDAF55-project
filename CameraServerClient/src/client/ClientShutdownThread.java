package client;

import java.io.IOException;
import java.net.Socket;

public class ClientShutdownThread extends Thread {

	private ClientConnectionMonitor monitor;

	public ClientShutdownThread(ClientConnectionMonitor mon) {
		monitor = mon;
	}

	// Wait for connection to shut down and then close the connection.
	public void run() {
		try {
			monitor.waitUntilShutdown();
		} catch (InterruptedException e) {
			// Interrupt means shutdown
		}

		// Close the socket before quitting
		try {
			Socket socket = monitor.getSocket();
			if (socket != null)
				socket.close();
		} catch (IOException e) {
			// Occurs if there is an error in closing the socket.
		}
		System.out.println("Exiting ClientShutdownThread");
	}
}