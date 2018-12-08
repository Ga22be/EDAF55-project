package server;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;


//import se.lth.cs.edaf55.proxycamera.AxisM3006V;
import se.lth.cs.edaf55.fakecamera.AxisM3006V;
import util.ByteUtils;
import util.ProjectPack;

public class ServerWriteDataThread extends Thread {
	// System monitor
	private ServerSharedData monitor;
	
	// camera information
	private AxisM3006V camera;
	
	private byte[] controlBuffer = new byte[ProjectPack.HEADER_SIZE];
	
	public ServerWriteDataThread(ServerSharedData monitor, AxisM3006V camera) {
		this.monitor = monitor;

		this.camera = camera;
		
	}

	// Send packages of random size to an active connection.
	public void run() {
		while (!monitor.isShutdown()) {
			try {
				// Blocking wait for connection
				monitor.waitUntilActive();
				
				System.out.println("Data writer is active");
				Socket socket = monitor.getSocket();
				OutputStream os = null;
				if (!monitor.isShutdown())
					os = socket.getOutputStream();
								
				// Send data packages of different sizes and detect motion
				while (true && !monitor.isShutdown()) {
					long nextDeadline = System.currentTimeMillis() + ServerSharedData.MOVIE_TIMEOUT;
					byte state = monitor.getState();
					
					// Retrieve image data from the camera
					byte[] packetBuffer = new byte[AxisM3006V.IMAGE_BUFFER_SIZE];
					int len = camera.getJPEG(packetBuffer, ProjectPack.PAYLOAD_OFFSET);

					// Retrieve a timestamp as a sequence of bytes.
					byte[] timeBuffer = new byte[AxisM3006V.TIME_ARRAY_SIZE];
					camera.getTime(packetBuffer, ProjectPack.TIMESTAMP_OFFSET);
					
					state = monitor.getState();
					
					boolean motionDetected = false;
					if ((state == ProjectPack.STATE_IDLE) || (state == ProjectPack.STATE_MOVIE)) {
						if (state == ProjectPack.STATE_IDLE && camera.motionDetected()) {	
							motionDetected = true;
							System.out.println("-------Pushing state change to movie towards client-------");
						}
					}
						
					state = monitor.getState();
					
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

					
					long timeToWait = nextDeadline-System.currentTimeMillis();
					monitor.incrementCounter();
					if(timeToWait > 0)
						Thread.sleep(timeToWait);
				}
			} catch (IOException e) {
				// Something happened with the connection
				//
				// Example: the connection is closed on the client side, but
				// the server is still trying to read data.
				monitor.setActive(false);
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