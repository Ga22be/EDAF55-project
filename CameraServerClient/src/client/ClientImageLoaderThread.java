package client;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import server.ServerSharedData;
import util.MovieFrame;
import util.ProjectPack;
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
	public void run() {
		while (!monitor.isShutdown()) {
			try {
				long nextDeadline = System.currentTimeMillis() + 35;
				// System.out.println("Trying to fetch frame");

				frames[0] = monitor.getFrame(0);
				frames[1] = monitor.getFrame(1);

				int waiting = -1;
				byte sync_state = monitor.getSyncState();
				if (sync_state == ClientSharedData.STATE_AUTO_SYNC || sync_state == ClientSharedData.STATE_FORCED_SYNC) {
					long diff = -1;
					long abs_diff = -1;
					if (frames[0] != null && frames[1] != null) {
						diff = frames[0].timestamp - frames[1].timestamp;
						abs_diff = Math.abs(diff);
						if (abs_diff <= 200 && sync_state != ClientSharedData.STATE_FORCED_SYNC) {
//							System.out.println("abs_diff: " + abs_diff);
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
						} else if (sync_state == ClientSharedData.STATE_FORCED_SYNC) {
							if (diff < 0) {
								// 1 is further ahead than 0
								waiting = 1;
							} else {
								// 0 is further ahead than
								waiting = 0;
							}
						} else {
							waiting = -1;
							Platform.runLater(() -> syncLabel.setAsync());
						}
					}
				} else {
					Platform.runLater(() -> syncLabel.setAsync());
				}

				for (int i = 0; i < Client.CAMERA_AMOUNT; i++) {
					if (frames[i] != null) {
						if (waiting == i) {
							continue;
						}
						ImageView iView = view[i];
						Image frame = frames[i].image;
						Label delayLabel = label[i];
						long delay = frames[i].timestamp - lastTimestamp[i];
						lastTimestamp[i] = frames[i].timestamp;
						Platform.runLater(() -> iView.setImage(frame));
						Platform.runLater(() -> delayLabel.setText((delay) + " ms"));
					}
				}
//				System.out.println(
//						"Getting frames and checking sync took: " + (System.currentTimeMillis() - (nextDeadline - 35)));

				// if (frames[0] != null) {
				// Platform.runLater(() -> view[0].setImage(frames[0].image));
				// long delay = frames[0].timestamp-lastTimestamp[0];
				// lastTimestamp[0] = frames[0].timestamp;
				// Platform.runLater(() -> label[0].setText((delay) + " ms"));
				// }
				// if (frames[1] != null) {
				// Platform.runLater(() -> view[1].setImage(frames[1].image));
				// long delay = frames[1].timestamp-lastTimestamp[1];
				// lastTimestamp[1] = frames[1].timestamp;
				// Platform.runLater(() -> label[1].setText((delay) + " ms"));
				// }

				// System.out.println("Time to execute image loader: " +
				// (System.currentTimeMillis()-timer))
				long timeout = nextDeadline - System.currentTimeMillis();
//				System.out.println("ImageLoader: " + timeout);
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
