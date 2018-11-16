package test;

import java.io.IOException;
import java.net.Socket;

public class TestClientShutdownThread extends Thread {

	private TestClientSharedData monitor;

	public TestClientShutdownThread(TestClientSharedData mon) {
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