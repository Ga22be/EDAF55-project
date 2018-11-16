package test;

public class TestClient {
	public static void main(String[] args) {
		// Connection monitor
		TestClientSharedData sharedData = new TestClientSharedData();

		// Connection managers
		TestClientConnectionThread connectionThread = new TestClientConnectionThread(sharedData, "127.0.0.1", 9090);
		TestClientShutdownThread shutdownThread = new TestClientShutdownThread(sharedData);

		// Data writer
		TestClientWriteThread writeThread = new TestClientWriteThread(sharedData);

		// Starting threads
		connectionThread.start();
		shutdownThread.start();
		writeThread.start();

	}
}
