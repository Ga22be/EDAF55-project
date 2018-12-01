package server;

import java.net.ServerSocket;
import java.net.Socket;

public class ServerSharedData {
	private ServerSocket serverSocket;
	private Socket socket;
	private boolean isActive;
	private boolean shutdown;
	private byte state;
	
	public static final int IDLE_TIMEOUT = 5000;
	public static final int MOVIE_TIMEOUT = 1000/25;	

	public ServerSharedData(String cameraHost, int cameraPort) {
		serverSocket = null;
		socket = null;
		isActive = false;
		shutdown = false;
		state = Byte.MIN_VALUE;
	}

	//
	//	Methods for keeping track of TCP connection
	//
	
	public synchronized ServerSocket getServerSocket() {
		return serverSocket;
	}

	public synchronized void setServerSocket(ServerSocket s) {
		serverSocket = s;
	}

	public synchronized Socket getSocket() {
		return socket;
	}

	public synchronized void setSocket(Socket s) {
		socket = s;
	}

	public synchronized void setActive(boolean active) {
		isActive = active;
		notifyAll();
	}

	public synchronized void waitUntilActive() throws InterruptedException {
		while (!isActive)
			wait();
	}

	public synchronized void waitUntilNotActive() throws InterruptedException {
		while (isActive)
			wait();
	}

	public synchronized void shutdown() {
		isActive = false;
		shutdown = true;
		notifyAll();
	}

	public synchronized boolean isShutdown() {
		return shutdown;
	}

	public synchronized void waitUntilShutdown() throws InterruptedException {
		while (!shutdown)
			wait();
	}
	
	//
	// Methods for handling of state
	//
	
	public synchronized boolean isStateMovie() {
		return state == Byte.MAX_VALUE;
	}
	
	public synchronized void setState(byte state) {
		this.state = state;
	}
}