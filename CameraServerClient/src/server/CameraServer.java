package server;

import java.util.Scanner;

import se.lth.cs.edaf55.proxycamera.AxisM3006V;
//import se.lth.cs.edaf55.fakecamera.AxisM3006V;

public class CameraServer {

	public static void main(String[] args) {

		// Connection monitor
		ServerSharedData sharedData = new ServerSharedData("argus-8.student.lth.se", 9999);

		// Connection managers
		ServerConnectionThread connectionThread = new ServerConnectionThread(sharedData, 9091);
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

		SimpleJPEGWebServer webServer = new SimpleJPEGWebServer(sharedData, camera, 8081);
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

		// Give sockets time to shut down
		try {
			Thread.sleep(100);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}

		System.exit(0);
	}

}
