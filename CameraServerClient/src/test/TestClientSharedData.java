package test;

import java.util.concurrent.ConcurrentLinkedQueue;

import util.MovieFrame;

public class TestClientSharedData {
	private boolean shutdown;
	
	// Video variables
	private byte state;
	private boolean[] stateIsUpToDate;
	private ConcurrentLinkedQueue<MovieFrame> frames;

	public TestClientSharedData() {
		state = Byte.MIN_VALUE;
		frames = new ConcurrentLinkedQueue<MovieFrame>();
		stateIsUpToDate = new boolean[] {true,true};
	}
	
	public synchronized void shutdown() {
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
	// Methods for handling of frame queue
	//

	public synchronized void frameArrived(byte[] frame, long timestamp) {
		frames.offer(new MovieFrame(frame, timestamp));
		notifyAll();
	}

	public synchronized MovieFrame getFrame() throws InterruptedException {
		while (frames.isEmpty() && !shutdown)
			wait();
		if (shutdown)
			return null;
		return frames.remove();

	}
	
	//
	// Methods for handling of system state
	//
	
	public synchronized void waitUntilStateChanged(int cameraIndex) throws InterruptedException {
		while(stateIsUpToDate[cameraIndex] && !shutdown) 
			wait();
		stateIsUpToDate[cameraIndex] = true;
	}
	
	public synchronized byte getState() {
		return state;
	}
	
	public synchronized void setState(byte state) {
		this.state = state;
		for (int i = 0; i < stateIsUpToDate.length; i++) {
			stateIsUpToDate[i] = false;
		}
		notifyAll();
	}
}
