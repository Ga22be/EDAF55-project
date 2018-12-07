package util;

import java.io.ByteArrayInputStream;

import javafx.scene.image.Image;

public class MovieFrame {
	public Image image;
	public long timestamp;
	
	// Simple wrapper for frame and timestamp
	public MovieFrame(byte[] image, long timestamp) {
		this.image = new Image(new ByteArrayInputStream(image));
		this.timestamp = timestamp;
	}
	
}
