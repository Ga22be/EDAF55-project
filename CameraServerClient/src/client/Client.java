package client;


import java.io.File;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import se.lth.cs.edaf55.Camera;
import util.MovementLabel;
import util.ProjectPack;
import util.SyncLabel;

/** A minimal GUI for viewing camera images. */
public class Client extends Application {
	public static final int CAMERA_AMOUNT = 2;
	
	private ClientSharedData sharedFrameData;
	private SharedConnectionData[] connectionMonitors = new SharedConnectionData[CAMERA_AMOUNT];
	private ClientCameraInteractor[] cameraInteractors = new ClientCameraInteractor[CAMERA_AMOUNT];
	
	private MovementLabel[] movementLabels = null;
	private SyncLabel syncStatus;
	
	@Override
	public void start(Stage primaryStage) throws Exception {
		// INITIALIZE CAMERA SERVER CONNECTION
		sharedFrameData = new ClientSharedData();	
		
		// Root pane for GUI
		BorderPane root = new BorderPane();
		
		// Image views for streams
		ImageView imageViews[] = {new ImageView(), new ImageView()};
//		File file0 = new File("D:\\git\\edaf55-project\\CameraServerClient\\src\\client\\cat0.jpg");
//		File file1 = new File("D:\\git\\edaf55-project\\CameraServerClient\\src\\client\\cat1.jpg");
//		Image image0 = new Image(file0.toURI().toString());
//		Image image1 = new Image(file1.toURI().toString());
//		imageViews[0].setImage(image0);
//		imageViews[1].setImage(image1);
		movementLabels = new MovementLabel[] {new MovementLabel("Movement"), new MovementLabel("Movement")};
		Label delayLabels[] = {new Label("- ms"), new Label("- ms")};
		VBox streamBoxes[] = {new VBox(), new VBox()};
		for (int i = 0; i < imageViews.length; i++) {
			streamBoxes[i].setAlignment(Pos.CENTER);
			streamBoxes[i].getChildren().addAll(movementLabels[i], imageViews[i], delayLabels[i]);
		}
		
		connectionMonitors[0] = new SharedConnectionData();
		cameraInteractors[0] = new ClientCameraInteractor(sharedFrameData, connectionMonitors[0], movementLabels[0], "127.0.0.1", 9090, 0);
		connectionMonitors[1] = new SharedConnectionData();
		cameraInteractors[1] = new ClientCameraInteractor(sharedFrameData, connectionMonitors[1], movementLabels[1], "127.0.0.1", 9091, 1);
		
		sharedFrameData.setState(ProjectPack.STATE_IDLE);
		
		
		
		HBox viewBox = new HBox();
		viewBox.getChildren().addAll(streamBoxes);
		root.setCenter(viewBox);
		
		// Buttons for interface
		
		// Frame state
		Button autoStateButton = new Button("Auto");
		Button resetIdleButton = new Button("Idle");
		Button forceIdleButton = new Button("Force Idle");
		Button forceMovieButton = new Button("Force Movie");
		HBox stateBox = new HBox();
		stateBox.getChildren().addAll(autoStateButton, resetIdleButton, forceIdleButton, forceMovieButton);
		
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
		
		// Sync state
		Button autoSyncButton = new Button("Auto");
		Button syncButton = new Button("Force Sync");
		Button asyncButton = new Button("Force Async");

		
		// Bottom control bar
		BorderPane bottomBox = new BorderPane();
		
		
		syncStatus = new SyncLabel("-");
		
		HBox syncBox = new HBox();
		syncBox.getChildren().addAll(syncButton, asyncButton, autoSyncButton);
		
		bottomBox.setCenter(syncStatus);
		bottomBox.setLeft(stateBox);
		bottomBox.setRight(syncBox);
		
		root.setBottom(bottomBox);
		
		Scene scene = new Scene(root, Camera.IMAGE_WIDTH * 2, Camera.IMAGE_HEIGHT + 70);
		primaryStage.setTitle("Client");
		primaryStage.setScene(scene);
		primaryStage.show();
		
		ClientImageLoaderThread loader = new ClientImageLoaderThread(sharedFrameData, imageViews, delayLabels, syncStatus);
		loader.start();
	}
	
	@Override
	public void stop() throws Exception {
		super.stop();
		for(SharedConnectionData monitor : connectionMonitors)
			monitor.shutdown();
		sharedFrameData.shutdown();
	}

	public static void main(String[] args) {
		Application.launch(args);
	}
}
