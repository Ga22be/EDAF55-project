package server;

import java.util.Scanner;

//import se.lth.cs.edaf55.proxycamera.AxisM3006V;
import se.lth.cs.edaf55.fakecamera.AxisM3006V;

public class CameraServer {

	public static void main(String[] args) {
		
		// Connection monitor
		ServerSharedData sharedData = new ServerSharedData("argus-6.student.lth.se", 9999);
		
		// Connection managers
		ServerConnectionThread connectionThread = new ServerConnectionThread(sharedData, 9090);
		ServerShutdownThread shutdownThread = new ServerShutdownThread(sharedData);
		
		// Data reader
		ServerReadThread readThread = new ServerReadThread(sharedData);
		ServerWriteDataThread writeThread = new ServerWriteDataThread(sharedData);
		
		// Starting threads
		connectionThread.start();
		shutdownThread.start();
		readThread.start();
		writeThread.start();
		
		// HTTP SERVER
		AxisM3006V camera = new AxisM3006V();
		camera.init();
		camera.setProxy(sharedData.getHost(), sharedData.getPort());
		
		SimpleJPEGWebServer webServer = new SimpleJPEGWebServer(sharedData, camera, 8080);
		webServer.start();
		
		// handle graceful shutdown of camera server
		Scanner reader = new Scanner(System.in);
		char command; 
		while(true) {
			command = reader.next(".").charAt(0);
			if (command == 'q') {
				sharedData.shutdown();
				break;
			}
		}
		reader.close();
		// Give sockets time to shut down
		try {
			Thread.sleep(200);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		
		System.exit(0);
	}

}
