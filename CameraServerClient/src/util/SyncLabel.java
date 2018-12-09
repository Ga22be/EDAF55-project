package util;

import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class SyncLabel extends Label {
	private final String sync = "Sync";
	private final String async = "Async";
	private final String forced_sync = "Forced Sync";
			
	// Label for sync text with predefined texts
	public SyncLabel(String text) {
		super(text);
		setFont(Font.font("System", FontWeight.BOLD, 20));
		setTextFill(Color.DARKBLUE);
	}
	
	public void setSync() {
		setText(sync);
	}
	
	public void setAsync() {
		setText(async);
	}
	
	public void setForcedSync() {
		setText(forced_sync);
	}

}
