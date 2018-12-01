package test;


import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import se.lth.cs.edaf55.Camera;

/** A minimal GUI for viewing camera images. */
public class TestClient extends Application {
	private SharedConnectionData sharedConnectionData;
	private TestClientSharedData sharedFrameData;

//	/** Connect to web server, load an image, and display it in the given ImageView. */
//	private void loadImage(ImageView imageView) {
//		Thread loader = new ImageLoaderThread(imageView);
//		loader.start();
//	}
	
	@Override
	public void start(Stage primaryStage) throws Exception {		
		//INITIALIZE CAMERA SERVER CONNECTION
		
		// Connection monitor
		sharedConnectionData = new SharedConnectionData();
		sharedFrameData = new TestClientSharedData();

		// Connection managers
		TestClientConnectionThread connectionThread = new TestClientConnectionThread(sharedConnectionData, "127.0.0.1", 9090);
		TestClientShutdownThread shutdownThread = new TestClientShutdownThread(sharedConnectionData);

		// Data writer
//		TestClientWriteThread writeThread = new TestClientWriteThread(sharedData);
		TestClientReadThread readThread = new TestClientReadThread(sharedConnectionData, sharedFrameData);

		// Starting threads
		connectionThread.start();
		shutdownThread.start();
//		writeThread.start();
		readThread.start();

		//BUILD GUI
		
		BorderPane root = new BorderPane();
		Button button = new Button("State switch");
		ImageView imageView = new ImageView();
		
//		button.setOnAction(e -> loadImage(imageView));

		root.setCenter(imageView);
		root.setBottom(button);
		
		Scene scene = new Scene(root, Camera.IMAGE_WIDTH, Camera.IMAGE_HEIGHT + 30);
		primaryStage.setTitle("TestClient");
		primaryStage.setScene(scene);
		primaryStage.show();
		
		TestClientImageLoaderThread loader = new TestClientImageLoaderThread(sharedFrameData, imageView);
		loader.start();
	}
	
	@Override
		public void stop() throws Exception {
			super.stop();
			sharedConnectionData.shutdown();
			sharedFrameData.shutdown();
		}

	public static void main(String[] args) {
		Application.launch(args);
	}
}

