package server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;

import com.sun.corba.se.impl.encoding.CodeSetConversion.BTCConverter;

//import se.lth.cs.edaf55.proxycamera.AxisM3006V;
import se.lth.cs.edaf55.fakecamera.AxisM3006V;

import util.ProjectPack;

public class ServerWriteDataThread extends Thread {

	private ServerSharedData monitor;
	
	private String CAMERA_HOST;
	private int CAMERA_PORT;
	private AxisM3006V camera;
	
	public ServerWriteDataThread(ServerSharedData mon, String host, int port) {
		monitor = mon;
		
		CAMERA_HOST = host;
		CAMERA_PORT = port;
		
		camera = new AxisM3006V();
		camera.init();
		camera.setProxy(CAMERA_HOST, CAMERA_PORT);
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
					long nextTimeout;
					if(monitor.isStateMovie())
						nextTimeout = System.currentTimeMillis() + ServerSharedData.MOVIE_TIMEOUT;
					else
						nextTimeout = System.currentTimeMillis() + ServerSharedData.IDLE_TIMEOUT;
					
					// Retrieve image data from the camera
					if (!camera.connect()) {
						System.out.println("Failed to connect to camera!");
						System.exit(1);
					}
					byte[] imageBuffer = new byte[AxisM3006V.IMAGE_BUFFER_SIZE];
					int len = camera.getJPEG(imageBuffer, 0);

					// Retrieve a timestamp as a sequence of bytes.
					byte[] timeBuffer = new byte[AxisM3006V.TIME_ARRAY_SIZE];
					camera.getTime(timeBuffer, 0);
					
					// This format is convenient for sending over the network,
					// but to use it, we need to convert it to a long.
					long time = ByteBuffer.wrap(timeBuffer).getLong();
					
					// Get camera state
					byte state = Byte.MIN_VALUE;
					if(camera.motionDetected())
						state = Byte.MAX_VALUE;
					
					if (!monitor.isStateMovie()) 
						monitor.setState(state);

					camera.close();
					
					byte[] packet = ProjectPack.pack(imageBuffer, len, time, state);
					
					// Send package
					os.write(packet, 0, packet.length);

					// Flush data
					os.flush();

					// Wait to send next packet in order to achieve expected frame rate
					Thread.sleep(nextTimeout-System.currentTimeMillis());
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