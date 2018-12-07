package client;

import java.util.concurrent.ConcurrentLinkedQueue;

import util.MovieFrame;
import util.ProjectPack;

public class ClientSharedData {
	public final static byte STATE_FORCED_ASYNC = Byte.MIN_VALUE;
	public final static byte STATE_FORCED_SYNC = Byte.MAX_VALUE;
	public final static byte STATE_AUTO_SYNC = 0;

	private boolean shutdown;

	// Video variables
	private byte movie_state;
	private byte sync_state;
	private boolean[] stateIsUpToDate;
	@SuppressWarnings("unchecked")
	private ConcurrentLinkedQueue<MovieFrame>[] frameQueues = (ConcurrentLinkedQueue<MovieFrame>[]) new ConcurrentLinkedQueue[2];

	public ClientSharedData() {
		movie_state = ProjectPack.STATE_IDLE;
		sync_state = STATE_AUTO_SYNC;
		stateIsUpToDate = new boolean[] { true, true };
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
//		while (frameQueues[cameraID].isEmpty() && !shutdown)
//			wait();
////			wait(10);
//		System.out.println(frameQueues[cameraID].size());
		return frameQueues[cameraID].poll();

	}

	//
	// Methods for handling of system video state
	//

	public synchronized void waitUntilVideoStateChanged(int cameraIndex) throws InterruptedException {
		while (stateIsUpToDate[cameraIndex] && !shutdown)
			wait();
		stateIsUpToDate[cameraIndex] = true;
	}

	public synchronized byte getVideoState() {
		return movie_state;
	}

	public synchronized void setVideoState(byte state) {
		this.movie_state = state;
		for (int i = 0; i < stateIsUpToDate.length; i++) {
			stateIsUpToDate[i] = false;
		}
		notifyAll();
	}

	//
	// Methods for handling of system sync state
	//

	public synchronized byte getSyncState() {
		return sync_state;
	}

	public synchronized void setSyncState(byte state) {
		this.sync_state = state;
		notifyAll();
	}

}
