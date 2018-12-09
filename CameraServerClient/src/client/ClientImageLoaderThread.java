package client;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import util.MovieFrame;
import util.SyncLabel;

public class ClientImageLoaderThread extends Thread {
	private ClientSharedData monitor;
	private ImageView view[];
	private Label label[];
	private SyncLabel syncLabel;
	private long[] lastTimestamp = new long[Client.CAMERA_AMOUNT];
	private MovieFrame[] frames = new MovieFrame[Client.CAMERA_AMOUNT];

	public ClientImageLoaderThread(ClientSharedData monitor, ImageView[] view, Label[] label, SyncLabel syncLabel) {
		this.syncLabel = syncLabel;
		this.monitor = monitor;
		this.view = view;
		this.label = label;
	}

	@Override
	// handles showing images and sync
	public void run() {
		while (!monitor.isShutdown()) {
			try {
				long nextDeadline = System.currentTimeMillis() + 35;

				// check if frames are available
				frames[0] = monitor.peekFrame(0);
				frames[1] = monitor.peekFrame(1);

				// sync handling
				int waiting = -1;
				byte sync_state = monitor.getSyncState();
				// if sync should happen
				if (sync_state == ClientSharedData.STATE_AUTO_SYNC || sync_state == ClientSharedData.STATE_FORCED_SYNC) {
					long diff = -1;
					long abs_diff = -1;
					// if both queues has frames TO sync
					if (frames[0] != null && frames[1] != null) {
						diff = frames[0].timestamp - frames[1].timestamp;
						abs_diff = Math.abs(diff);
						// if sync state is auto and delay is less than 200ms
						if (abs_diff <= 200 && sync_state != ClientSharedData.STATE_FORCED_SYNC) {
							Platform.runLater(() -> syncLabel.setSync());
							if (abs_diff > 60) {
								if (diff < 0) {
									// 1 is further ahead than 0
									waiting = 1;
								} else {
									// 0 is further ahead than
									waiting = 0;
								}
							}
						// if sync state is forced sync sync no matter what
						} else if (sync_state == ClientSharedData.STATE_FORCED_SYNC) {
							if (diff < 0) {
								// 1 is further ahead than 0
								waiting = 1;
							} else {
								// 0 is further ahead than
								waiting = 0;
							}
							Platform.runLater(() -> syncLabel.setForcedSync());
						// if auto sync but delay is outside 200ms
						} else {
							waiting = -1;
							Platform.runLater(() -> syncLabel.setAsync());
						}
					}
				// if sync state is forced async
				} else {
					Platform.runLater(() -> syncLabel.setAsync());
				}

				// show frames
				for (int i = 0; i < Client.CAMERA_AMOUNT; i++) {
					if (frames[i] != null) {
						if (waiting == i) {
							// if ahead, wait
							continue;
						}
						// Remove frame from queue and show it
						frames[i] = monitor.pollFrame(i);
						ImageView iView = view[i];
						Image frame = frames[i].image;
						Label delayLabel = label[i];
						long delay = frames[i].timestamp - lastTimestamp[i];
						lastTimestamp[i] = frames[i].timestamp;
						Platform.runLater(() -> iView.setImage(frame));
						Platform.runLater(() -> delayLabel.setText((delay) + " ms"));
					}
				}
				
				// wait some before trying to show new frames 
				long timeout = nextDeadline - System.currentTimeMillis();
				// if the sleep time is short, skip so that the system can catch up
				if (timeout > 20)
					Thread.sleep(timeout);

			} catch (InterruptedException e) {
				System.err.println("ImageLoader was interrupted");
				e.printStackTrace();
			}
		}

		System.out.println("Exiting ClientImageLoaderThread");
	}

}
