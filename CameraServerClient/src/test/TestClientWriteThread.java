package test;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

import util.Pack;

public class TestClientWriteThread extends Thread {

	private SharedConnectionData monitor;
	private byte[] buffer;

	public TestClientWriteThread(SharedConnectionData mon) {
		monitor = mon;
		buffer = new byte[8192];
	}

	// Send packages of random size to an active connection.
	public void run() {
		while (!monitor.isShutdown()) {
			try {
				// Blocking wait for connection
				monitor.waitUntilActive();

				Socket socket = monitor.getSocket();
				OutputStream os = socket.getOutputStream();

				// Send data packages of different sizes
				while (true) {
					int size = Pack.pack(buffer);
					StringBuilder sb = new StringBuilder("ClientWriteThread, Size: ");
					sb.append(Integer.toString(size));
					sb.append(", Buffer: ");
					sb.append(new String(buffer, "UTF-8"));
					System.out.println(sb.toString());
					// Utils.printBuffer("ServerWriteThread", size, buffer);

					// Send package
					os.write(buffer, 0, size);

					// Flush data
					os.flush();

					// "Fake" work done before sending next package
					Thread.sleep(2000);
				}
			} catch (IOException e) {
				// Something happened with the connection
				//
				// Example: the connection is closed on the client side, but
				// the server is still trying to read data.
				monitor.setActive(false);
				System.out.println("No connection on client side");
			} catch (InterruptedException e) {
				// Interrupt means shutdown
				monitor.shutdown();
				break;
			}
		}

		System.out.println("Exiting ClientWriteThread");
	}
}