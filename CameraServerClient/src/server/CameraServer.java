package server;

public class CameraServer {

	public static void main(String[] args) {
		
		// Connection monitor
		ServerSharedData sharedData = new ServerSharedData("argus-7.student.lth.se", 9999);
		
		// Connection managers
		ServerConnectionThread connectionThread = new ServerConnectionThread(sharedData, 9090);
		ServerShutdownThread shutdownThread = new ServerShutdownThread(sharedData);
		
		// Data reader
		ServerReadThread readThread = new ServerReadThread(sharedData);
		ServerWriteDataThread writeThread = new ServerWriteDataThread(sharedData, "argus-7.student.lth.se", 9999);
		
		// Starting threads
		connectionThread.start();
		shutdownThread.start();
//		readThread.start();
		writeThread.start();
	}

}
