package test;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import se.lth.cs.edaf55.Camera;
import util.MovementLabel;
import util.ProjectPack;

/** A minimal GUI for viewing camera images. */
public class TestClient extends Application {
	private SharedConnectionData sharedConnectionData;
	private TestClientSharedData sharedFrameData;
	private MovementLabel movementLabel[] = new MovementLabel[2];

	@Override
	public void start(Stage primaryStage) throws Exception {
		movementLabel[0] = new MovementLabel("Movement");

		// INITIALIZE CAMERA SERVER CONNECTION
		sharedFrameData = new TestClientSharedData();
		
		TestClientCameraInteractor cameraInteractor = new TestClientCameraInteractor(sharedFrameData, movementLabel[0], "127.0.0.1", 9090);

		// BUILD GUI

		BorderPane root = new BorderPane();
		Label timeLabel = new Label("- ms");
		ImageView imageView = new ImageView();

		Button autoStateButton = new Button("Auto");
		Button resetIdleButton = new Button("Idle");
		Button forceIdleButton = new Button("Force Idle");
		Button forceMovieButton = new Button("Force Movie");
		HBox buttonBox = new HBox();
		buttonBox.getChildren().addAll(autoStateButton, resetIdleButton, forceIdleButton, forceMovieButton);

		autoStateButton.setOnAction(e -> {
			byte newState = ProjectPack.STATE_IDLE;
			byte currentState = sharedFrameData.getState();
			if (currentState == ProjectPack.STATE_MOVIE) {
				newState = ProjectPack.STATE_MOVIE;
			}
			sharedFrameData.setState(newState);
			System.out.println("State changed to auto");
		});

		resetIdleButton.setOnAction(e -> {
			sharedFrameData.setState(ProjectPack.STATE_IDLE);
			System.out.println("State changed to idle");
		});
		forceIdleButton.setOnAction(e -> {
			sharedFrameData.setState(ProjectPack.STATE_FORCED_IDLE);
			System.out.println("State changed to forced idle");
		});
		forceMovieButton.setOnAction(e -> {
			sharedFrameData.setState(ProjectPack.STATE_FORCED_MOVIE);
			System.out.println("State changed to forced movie");
		});

		// DIS BE FLASHING LABEL, MAKE METHOD AND APPLY WHEN MOVEMENT

		root.setTop(movementLabel[0]);

		root.setCenter(imageView);
		BorderPane bottomBox = new BorderPane();
		bottomBox.setLeft(buttonBox);
		bottomBox.setCenter(timeLabel);
		root.setBottom(bottomBox);

		Scene scene = new Scene(root, Camera.IMAGE_WIDTH, Camera.IMAGE_HEIGHT + 60);
		primaryStage.setTitle("TestClient");
		primaryStage.setScene(scene);
		primaryStage.show();

		TestClientImageLoaderThread loader = new TestClientImageLoaderThread(sharedFrameData, imageView, timeLabel);
		loader.start();
	}

	@Override
	public void stop() throws Exception {
		super.stop();
//		sharedConnectionData.shutdown();
		sharedFrameData.shutdown();
	}

	public static void main(String[] args) {
		Application.launch(args);
	}
}
