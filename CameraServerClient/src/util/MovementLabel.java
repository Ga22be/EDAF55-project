package util;

import javafx.animation.FadeTransition;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class MovementLabel extends Label {
	
	// Warning label with built in flashing method
	public MovementLabel(String text) {
		super(text);
		setFont(Font.font("System", FontWeight.BOLD, 16));
		setTextFill(Color.RED);
		setVisible(false);
	}
	
	// Flashing method
	public void flashMovement() {
        FadeTransition fadeTransition = new FadeTransition(Duration.seconds(0.5), this);
        fadeTransition.setFromValue(0.0);
        fadeTransition.setToValue(1.0);
        fadeTransition.setCycleCount(6);
        fadeTransition.setOnFinished(e -> setVisible(false));
        setVisible(true);
        fadeTransition.play();
	}

}
