package util;

public class PacketMetadata {
	public byte state;
	public long timestamp;
	public int payload_length;
	
	// Simple wrapper for metadata from a packet
	public PacketMetadata(byte state, long timestamp, int payload_length) {
		this.state = state;
		this.timestamp = timestamp;
		this.payload_length = payload_length;
	}

}
