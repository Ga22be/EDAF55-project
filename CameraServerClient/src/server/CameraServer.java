package server;

//import se.lth.cs.edaf55.proxycamera.AxisM3006V;
import se.lth.cs.edaf55.fakecamera.AxisM3006V;

public class CameraServer {

	public static void main(String[] args) {
		
		// Connection monitor
		ServerSharedData sharedData = new ServerSharedData("argus-7.student.lth.se", 9999);
		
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
		camera.setProxy(ServerSharedData.HOST, ServerSharedData.PORT);
		
		SimpleJPEGWebServer webServer = new SimpleJPEGWebServer(camera);
//		webServer.start();
	}

}
