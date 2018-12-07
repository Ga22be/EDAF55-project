package util;

import javafx.animation.FadeTransition;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class SyncLabel extends Label {
	private final String sync = "Sync";
	private final String async = "Async";
	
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

}
