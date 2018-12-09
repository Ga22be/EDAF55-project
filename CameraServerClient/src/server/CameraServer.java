package server;

import java.util.Scanner;

//import se.lth.cs.edaf55.proxycamera.AxisM3006V;
import se.lth.cs.edaf55.fakecamera.AxisM3006V;

public class CameraServer {

	public static void main(String[] args) {
		
		// ==========================================
		// =	Set which camera to launch, 0 or 1	=
		// ==========================================
		int toLaunch = 1; // 0 or 1
		
		// General config
		int cameraID = 6 + (toLaunch*2);
		int cameraPort = 9999;
		int cameraServerPort = 9090+toLaunch;
		int cameraWebServerPort = 8080+toLaunch;
		
		// Connection monitor
		ServerSharedData sharedData = new ServerSharedData("argus-" + cameraID + ".student.lth.se", cameraPort);

		// Create connection to camera
		AxisM3006V camera = new AxisM3006V();
		camera.init();
		camera.setProxy(sharedData.getHost(), sharedData.getPort());
		
		// Establish camera connection
		if (!camera.connect()) {
			System.out.println("Failed to connect to camera!");
			System.exit(1);
		}


		// Connection managers
		ServerConnectionThread connectionThread = new ServerConnectionThread(sharedData, cameraServerPort);
		ServerShutdownThread shutdownThread = new ServerShutdownThread(sharedData);

		// Data reader
		ServerReadThread readThread = new ServerReadThread(sharedData);
		ServerWriteDataThread writeThread = new ServerWriteDataThread(sharedData, camera);

		// Starting threads
		connectionThread.start();
		shutdownThread.start();
		readThread.start();
		writeThread.start();

		// HTTP SERVER

		SimpleJPEGWebServer webServer = new SimpleJPEGWebServer(sharedData, camera, cameraWebServerPort);
		webServer.start();

		// handle graceful shutdown of camera server
		Scanner reader = new Scanner(System.in);
		char command;
		while (true) {
			command = reader.next().charAt(0);
			if (Character.toLowerCase(command) == 'q') {
				sharedData.shutdown();
				break;
			} else {
				System.out.println("To quit type: q");
			}
		}
		reader.close();
		camera.close();

		// Give sockets time to shut down
		try {
			Thread.sleep(100);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		System.exit(0);
	}

}
