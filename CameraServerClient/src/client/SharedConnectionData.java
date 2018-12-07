package client;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.sun.swing.internal.plaf.synth.resources.synth;

import util.MovieFrame;

public class SharedConnectionData {
	// Connection state
	private ServerSocket serverSocket;
	private Socket socket;
	private boolean isActive;
	private boolean shutdown;
	

	public SharedConnectionData() {
		serverSocket = null;
		socket = null;
		isActive = false;
		shutdown = false;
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
	
}