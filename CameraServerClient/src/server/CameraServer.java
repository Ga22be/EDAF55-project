package server;

public class CameraServer {

	public static void main(String[] args) {
		
		// Connection monitor
		ServerSharedData sharedData = new ServerSharedData();
		
		// Connection managers
		ServerConnectionThread connectionThread = new ServerConnectionThread(sharedData, 9090);
		ServerShutdownThread shutdownThread = new ServerShutdownThread(sharedData);
		
		// Data reader
		ServerReadThread readThread = new ServerReadThread(sharedData);
		
		// Starting threads
		connectionThread.start();
		shutdownThread.start();
		readThread.start();
	}

}
