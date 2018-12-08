package server;

import java.net.ServerSocket;
import java.net.Socket;

import util.ProjectPack;

public class ServerSharedData {
	// Constants for video streams
	public static final int MOVIE_FRAMERATE = 25;
	public static final int IDLE_TIMEOUT = 5000;
	public static final int MOVIE_TIMEOUT = 1000/MOVIE_FRAMERATE;
	
	// Camera address
	private String cameraHost;
	private int cameraPort;
	
	// Connection state
	private ServerSocket serverSocket;
	private Socket socket;
	private boolean isActive;
	private boolean shutdown;
	private byte state;
	
	// Frames sending counter
	private int loopCounter = 0;
	

	public ServerSharedData(String cameraHost, int cameraPort) {
		this.cameraHost = cameraHost;
		this.cameraPort = cameraPort;
		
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
		while (!isActive && !shutdown)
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
		return state == ProjectPack.STATE_MOVIE;
	}

	public synchronized byte getState() {
		return state;
	}
	
	public synchronized void setState(byte state) {
		this.state = state;
	}
	
	//
	// Methods for handling of loop count
	//
	
	public synchronized void resetCounter() {
		loopCounter = 0;
	}
	
	public synchronized void incrementCounter() {
		loopCounter = (loopCounter+1)%(MOVIE_FRAMERATE*5);
	}
	
	public synchronized int getLoopCounter() {
		return loopCounter;
	}

	//
	// Methods for getting camera address
	//
	
	public synchronized String getHost() {
		return cameraHost;
	}
	
	public synchronized int getPort() {
		return cameraPort;
	}
}
