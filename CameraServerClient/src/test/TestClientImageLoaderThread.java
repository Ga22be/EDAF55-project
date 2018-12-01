package test;

import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import util.MovieFrame;

public class TestClientImageLoaderThread extends Thread {
	private TestClientSharedData monitor;
	private ImageView view;

	public TestClientImageLoaderThread(TestClientSharedData mon, ImageView view) {
		monitor = mon;
		this.view = view;
	}

	@Override
	public void run() {
		while (!monitor.isShutdown()) {
			try {
				System.out.println("Trying to fetch frame");
				MovieFrame frame = monitor.getFrame();

				if (frame != null) {
					System.out.println("Frame fetched, showing");
					Platform.runLater(() -> view.setImage(frame.image));
				}

			} catch (InterruptedException e) {
				System.err.println("ImageLoader was interrupted");
				e.printStackTrace();
			}
		}

		System.out.println("Exiting ClientImageLoaderThread");
	}

}
