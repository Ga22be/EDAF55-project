package test;

import util.MovementLabel;

public class TestClientCameraInteractor {
	private SharedConnectionData connectionMonitor;
	
	private TestClientConnectionThread connectionThread;
	private TestClientShutdownThread shutdownThread;
	
	private TestClientReadThread readThread;
	private TestClientWriteThread writeThread;
	
	public TestClientCameraInteractor(TestClientSharedData frameMonitor, MovementLabel movementLabel, String uri, int port) {
		// Connection monitor
		connectionMonitor = new SharedConnectionData();
		
		// Connection managers
		connectionThread = new TestClientConnectionThread(connectionMonitor, uri, port);
		shutdownThread = new TestClientShutdownThread(connectionMonitor);
		
		// Data writer
		readThread = new TestClientReadThread(connectionMonitor, frameMonitor, movementLabel);
		writeThread = new TestClientWriteThread(connectionMonitor, frameMonitor);
		
		// Starting threads
		connectionThread.start();
		shutdownThread.start();
		writeThread.start();
		readThread.start();
	}

}
