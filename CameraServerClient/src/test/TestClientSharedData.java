package test;

import java.util.concurrent.ConcurrentLinkedQueue;

import util.MovieFrame;

public class TestClientSharedData {
	private boolean shutdown;
	
	// Video variables
	private byte state;
	private ConcurrentLinkedQueue<MovieFrame> frames;

	public TestClientSharedData() {
		state = Byte.MIN_VALUE;
		frames = new ConcurrentLinkedQueue<MovieFrame>();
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
}
