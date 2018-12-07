package test;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import util.MovieFrame;

public class TestClientImageLoaderThread extends Thread {
	private TestClientSharedData monitor;
	private ImageView view;
	private Label label;
	private long lastTimestamp;

	public TestClientImageLoaderThread(TestClientSharedData mon, ImageView view, Label label) {
		monitor = mon;
		this.view = view;
		this.label = label;
	}

	@Override
	public void run() {
		while (!monitor.isShutdown()) {
			try {
//				System.out.println("Trying to fetch frame");
				MovieFrame frame = monitor.getFrame();

				if (frame != null) {
//					System.out.println("Frame fetched, showing");
					Platform.runLater(() -> view.setImage(frame.image));
					long delay = frame.timestamp-lastTimestamp;
					lastTimestamp = frame.timestamp;
					Platform.runLater(() -> label.setText((delay) + " ms"));
				}

			} catch (InterruptedException e) {
				System.err.println("ImageLoader was interrupted");
				e.printStackTrace();
			}
		}

		System.out.println("Exiting ClientImageLoaderThread");
	}

}
