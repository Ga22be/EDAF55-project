package client;


import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import se.lth.cs.edaf55.Camera;
import util.MovementLabel;
import util.ProjectPack;
import util.SyncLabel;

/** A minimal GUI for viewing camera images. */
public class Client extends Application {
	public static final int CAMERA_AMOUNT = 2;
	
	private ClientSharedData sharedFrameData;
	private ClientSharedConnectionData[] connectionMonitors = new ClientSharedConnectionData[CAMERA_AMOUNT];
	private ClientCameraInteractor[] cameraInteractors = new ClientCameraInteractor[CAMERA_AMOUNT];
	
	private MovementLabel[] movementLabels = null;
	private SyncLabel syncStatus;
	
	@Override
	public void start(Stage primaryStage) throws Exception {
		//
		// BUILDING STREAMING BOXES
		//
		
		// Root pane for GUI
		BorderPane root = new BorderPane();
		
		// Image views for streams
		ImageView imageViews[] = {new ImageView(), new ImageView()};
		// Flashing labels for signaling of movement detection
		movementLabels = new MovementLabel[] {new MovementLabel("Movement"), new MovementLabel("Movement")};
		// Labels for printing inter-frame delay
		Label delayLabels[] = {new Label("- ms"), new Label("- ms")};
		VBox streamBoxes[] = {new VBox(), new VBox()};
		for (int i = 0; i < imageViews.length; i++) {
			streamBoxes[i].setAlignment(Pos.CENTER);
			streamBoxes[i].getChildren().addAll(movementLabels[i], imageViews[i], delayLabels[i]);
		}

		
		//
		// INITIALIZE CAMERA SERVER CONNECTION
		//
		sharedFrameData = new ClientSharedData();	
		
		for (int i = 0; i < Client.CAMERA_AMOUNT; i++) {
			connectionMonitors[i] = new ClientSharedConnectionData();
			cameraInteractors[i] = new ClientCameraInteractor(sharedFrameData, connectionMonitors[i], movementLabels[i], "127.0.0.1", 9090, i);		
		}
		
//		connectionMonitors[0] = new SharedConnectionData();
//		cameraInteractors[0] = new ClientCameraInteractor(sharedFrameData, connectionMonitors[0], movementLabels[0], "127.0.0.1", 9090, 0);
//		connectionMonitors[1] = new SharedConnectionData();
//		cameraInteractors[1] = new ClientCameraInteractor(sharedFrameData, connectionMonitors[1], movementLabels[1], "127.0.0.1", 9091, 1);
		
		sharedFrameData.setVideoState(ProjectPack.STATE_IDLE);
		
		//
		// BUILD THE REST OF THE UI
		//
		
		HBox viewBox = new HBox();
		viewBox.getChildren().addAll(streamBoxes);
		root.setCenter(viewBox);
		
		// Buttons for interface
		
		// Video state handling
		Button autoStateButton = new Button("Auto");
		Button resetIdleButton = new Button("Idle");
		Button forceIdleButton = new Button("Force Idle");
		Button forceMovieButton = new Button("Force Movie");
		HBox stateBox = new HBox();
		stateBox.getChildren().addAll(autoStateButton, resetIdleButton, forceIdleButton, forceMovieButton);
		
		autoStateButton.setOnAction(e -> {
			byte newState = ProjectPack.STATE_IDLE;
			byte currentState = sharedFrameData.getVideoState();
			if (currentState == ProjectPack.STATE_MOVIE) {
				newState = ProjectPack.STATE_MOVIE;
			}
			sharedFrameData.setVideoState(newState);
			System.out.println("Video state changed to auto");
		});
		resetIdleButton.setOnAction(e -> {
			sharedFrameData.setVideoState(ProjectPack.STATE_IDLE);
			System.out.println("Video state changed to idle");
		});
		forceIdleButton.setOnAction(e -> {
			sharedFrameData.setVideoState(ProjectPack.STATE_FORCED_IDLE);
			System.out.println("Video state changed to forced idle");
		});
		forceMovieButton.setOnAction(e -> {
			sharedFrameData.setVideoState(ProjectPack.STATE_FORCED_MOVIE);
			System.out.println("Video state changed to forced movie");
		});
		
		// Sync state
		Button autoSyncButton = new Button("Auto");
		Button syncButton = new Button("Force Sync");
		Button asyncButton = new Button("Force Async");
		
		autoSyncButton.setOnAction(e -> {
			sharedFrameData.setSyncState(ClientSharedData.STATE_AUTO_SYNC);
			System.out.println("Sync state changed to auto");
		});
		syncButton.setOnAction(e -> {
			sharedFrameData.setSyncState(ClientSharedData.STATE_FORCED_SYNC);
			System.out.println("Sync state changed to forced sync");
		});
		asyncButton.setOnAction(e -> {
			sharedFrameData.setSyncState(ClientSharedData.STATE_FORCED_ASYNC);
			System.out.println("Sync state changed to forced async");
		});
		
		// Bottom control bar
		BorderPane bottomBox = new BorderPane();
		
		
		syncStatus = new SyncLabel("Async");
		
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
		
		// Create and start thread which will load all images to interface and handle sync
		ClientImageLoaderThread loader = new ClientImageLoaderThread(sharedFrameData, imageViews, delayLabels, syncStatus);
		loader.start();
	}
	
	// Handling gracefull shutdown
	@Override
	public void stop() throws Exception {
		super.stop();
		for(ClientSharedConnectionData monitor : connectionMonitors)
			monitor.shutdown();
		sharedFrameData.shutdown();
	}

	public static void main(String[] args) {
		Application.launch(args);
	}
}
