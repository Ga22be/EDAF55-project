package client;

import util.MovementLabel;

public class ClientCameraInteractor {
	
	private ClientConnectionThread connectionThread;
	private ClientShutdownThread shutdownThread;
	
	private ClientReadThread readThread;
	private ClientWriteThread writeThread;
	
	public ClientCameraInteractor(ClientSharedData frameMonitor, ClientSharedConnectionData connectionMonitor, MovementLabel movementLabel, String uri, int port, int cameraID) {
		// Connection managers
		connectionThread = new ClientConnectionThread(connectionMonitor, uri, port);
		shutdownThread = new ClientShutdownThread(connectionMonitor);
		
		// Data writer
		readThread = new ClientReadThread(connectionMonitor, frameMonitor, movementLabel, cameraID);
		writeThread = new ClientWriteThread(connectionMonitor, frameMonitor, cameraID);
		
		// Starting threads
		connectionThread.start();
		shutdownThread.start();
		writeThread.start();
		readThread.start();
	}

}
