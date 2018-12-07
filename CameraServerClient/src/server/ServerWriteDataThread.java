package server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;

import com.sun.corba.se.impl.encoding.CodeSetConversion.BTCConverter;

import se.lth.cs.edaf55.proxycamera.AxisM3006V;
//import se.lth.cs.edaf55.fakecamera.AxisM3006V;
import util.ByteUtils;
import util.ProjectPack;

public class ServerWriteDataThread extends Thread {

	private ServerSharedData monitor;
	
	private String CAMERA_HOST;
	private int CAMERA_PORT;
	private AxisM3006V camera;
	
	private int loopCounter = 0;
	private byte[] controlBuffer = new byte[ProjectPack.HEADER_SIZE];
	
	public ServerWriteDataThread(ServerSharedData mon) {
		monitor = mon;
		
		CAMERA_HOST = monitor.getHost();
		CAMERA_PORT = monitor.getPort();
		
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
				
				System.out.println("Data writer is active");
				Socket socket = monitor.getSocket();
				OutputStream os = null; // = socket.getOutputStream();
				if (!monitor.isShutdown())
					os = socket.getOutputStream();
				
				// Establish camera connection
				if (!camera.connect()) {
					System.out.println("Failed to connect to camera!");
					System.exit(1);
				}
				
				// Send data packages of different sizes
				while (true && !monitor.isShutdown()) {
//					long timer = System.currentTimeMillis();
					long nextDeadline = System.currentTimeMillis() + ServerSharedData.MOVIE_TIMEOUT;
					byte state = monitor.getState();
//					if((state == ProjectPack.STATE_FORCED_MOVIE) || (state == ProjectPack.STATE_MOVIE))
//						nextTimeout = System.currentTimeMillis() + ServerSharedData.MOVIE_TIMEOUT;
//					else
//						nextTimeout = System.currentTimeMillis() + ServerSharedData.IDLE_TIMEOUT;
					
					
//					System.out.println("Sending...");
					
					// Retrieve image data from the camera
					byte[] packetBuffer = new byte[AxisM3006V.IMAGE_BUFFER_SIZE];
					int len = camera.getJPEG(packetBuffer, ProjectPack.PAYLOAD_OFFSET);

					// Retrieve a timestamp as a sequence of bytes.
					byte[] timeBuffer = new byte[AxisM3006V.TIME_ARRAY_SIZE];
//					camera.getTime(timeBuffer, imageBuffer);
					camera.getTime(packetBuffer, ProjectPack.TIMESTAMP_OFFSET);
					
					// This format is convenient for sending over the network,
					// but to use it, we need to convert it to a long.
//					long time = ByteBuffer.wrap(timeBuffer).getLong();
					
					// Get camera state
//					byte state;
//					if(camera.motionDetected() && !(monitor.getState() == ProjectPack.STATE_MOVIE))
//						monitor.setState(Byte.MAX_VALUE);
					state = monitor.getState();
//					System.out.println("State is: " + state);
					
					boolean motionDetected = false;
					if ((state == ProjectPack.STATE_IDLE) || (state == ProjectPack.STATE_MOVIE)) {
//						System.out.println("State is of idle type, trying to detect motion");
						if (state == ProjectPack.STATE_IDLE && camera.motionDetected()) {	
//							monitor.setState(ProjectPack.STATE_MOVIE);
							motionDetected = true;
							System.out.println("-------Pushing state change to movie towards client-------");
						}
					}
						
					state = monitor.getState();
					
//					byte[] packet = ProjectPack.pack(packetBuffer, len, timeBuffer, state);
					
//					System.out.println("Payload length: " + len);
//					System.out.println("Sending packet of lenght: " + packet.length);
//					System.out.println("This gives header of length: " + (packet.length-len) + ", which should be: " + ProjectPack.HEADER_SIZE);
					int total_length;
					boolean send = true;
					if ((state == ProjectPack.STATE_IDLE || state == ProjectPack.STATE_FORCED_IDLE) && monitor.getLoopCounter() != 0)
						send = false;
						
					if(send) {
						if (motionDetected)
							state = ProjectPack.STATE_MOVIE;
						total_length = ProjectPack.pack(packetBuffer, len, timeBuffer, state);
						// Send package
						os.write(packetBuffer, 0, total_length);
						
						// Flush data
						os.flush();						
					} else if (motionDetected) {
						// Create state change message
						total_length = ProjectPack.pack(controlBuffer, 0, ByteUtils.longToBytes(0), ProjectPack.STATE_MOVIE);
						
						// Send package
						os.write(controlBuffer, 0, total_length);
						
						// Flush data
						os.flush();	
					}

					
//					System.out.println("Time it took to send: " + (System.currentTimeMillis()-timer));
					// Wait to send next packet in order to achieve expected frame rate
//					System.out.println("Waiting until next send...");
//					if(timeToWait > 0 && !(monitor.isStateMovie() && timeToWait > 100))
					long timeToWait = nextDeadline-System.currentTimeMillis();
					monitor.incrementCounter();
//					loopCounter = (loopCounter+1)%(ServerSharedData.MOVIE_FRAMERATE*5);
					if(timeToWait > 0)
						Thread.sleep(timeToWait);
				}
			} catch (IOException e) {
				// Something happened with the connection
				//
				// Example: the connection is closed on the client side, but
				// the server is still trying to read data.
				monitor.setActive(false);
				camera.close();
				System.out.println("No connection on server writer side");
			} catch (InterruptedException e) {
				// Interrupt means shutdown
				monitor.shutdown();
				break;
			}
		}

		System.out.println("Exiting ClientWriteThread");
	}
}