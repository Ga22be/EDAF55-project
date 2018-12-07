package client;

import java.util.concurrent.ConcurrentLinkedQueue;

import util.MovieFrame;

public class ClientSharedData {
	private boolean shutdown;
	
	// Video variables
	private byte state;
	private boolean[] stateIsUpToDate;
	@SuppressWarnings("unchecked")
	private ConcurrentLinkedQueue<MovieFrame>[] frameQueues = (ConcurrentLinkedQueue<MovieFrame>[]) new ConcurrentLinkedQueue[2];

	public ClientSharedData() {
		state = Byte.MIN_VALUE;
		stateIsUpToDate = new boolean[] {true,true};
		for (int i = 0; i < Client.CAMERA_AMOUNT; i++) 
			frameQueues[i] = new ConcurrentLinkedQueue<MovieFrame>();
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

	public synchronized void frameArrived(byte[] frame, long timestamp, int cameraID) {
		frameQueues[cameraID].offer(new MovieFrame(frame, timestamp));
		notifyAll();
	}

	public synchronized MovieFrame getFrame(int cameraID) throws InterruptedException {
		while (frameQueues[cameraID].isEmpty() && !shutdown)
			wait(200);
//			wait();
		System.out.println(frameQueues[cameraID].size());
		return frameQueues[cameraID].poll();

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
