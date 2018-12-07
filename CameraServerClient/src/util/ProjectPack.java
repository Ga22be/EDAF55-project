package util;

public class ProjectPack {
	// Sizes of packet parts 
	public static final int STATE_SIZE = Byte.BYTES;
	public static final int TIMESTAMP_SIZE = Long.BYTES;
	public static final int PAYLOAD_LENGTH_SIZE = Integer.BYTES;
	public static final int CRC_SIZE = Integer.BYTES;
	public static final int HEADER_SIZE = STATE_SIZE + TIMESTAMP_SIZE + PAYLOAD_LENGTH_SIZE + CRC_SIZE;
	
	// Offsets of packet parts
	public static final int STATE_OFFSET = 0;
	public static final int TIMESTAMP_OFFSET = STATE_SIZE;
	public static final int PAYLOAD_LENGTH_OFFSET = TIMESTAMP_OFFSET + TIMESTAMP_SIZE;
	public static final int CRC_OFFSET = PAYLOAD_LENGTH_OFFSET + PAYLOAD_LENGTH_SIZE;
	public static final int PAYLOAD_OFFSET = CRC_OFFSET + CRC_SIZE;
	
	// Definition of states
	public static final byte STATE_FORCED_MOVIE = Byte.MAX_VALUE/2;
	public static final byte STATE_FORCED_IDLE = Byte.MIN_VALUE/2;
	public static final byte STATE_MOVIE = Byte.MAX_VALUE;
	public static final byte STATE_IDLE = Byte.MIN_VALUE;

	// Pack data into byte array buffer
	// Return packet
	public static int pack(byte[] packet, int image_len, byte[] timestamp, byte state) {
		// Randomize size of package
		int payload_size = image_len;
		int total_size = HEADER_SIZE + payload_size;

//		byte[] packet = new byte[total_size];
		
		// Manufacture bytes of header		
//		byte[] timestamp_bytes = ByteUtils.longToBytes(timestamp);
		byte[] payload_length_bytes = ByteUtils.intToBytes(payload_size);

		// Set header to buffer
		packet[STATE_OFFSET] = state;
//		System.arraycopy(timestamp,		 		0, packet, TIMESTAMP_OFFSET, 		TIMESTAMP_SIZE);
		System.arraycopy(payload_length_bytes, 	0, packet, PAYLOAD_LENGTH_OFFSET, 	PAYLOAD_LENGTH_SIZE);
//		System.arraycopy(image, 				0, packet, PAYLOAD_OFFSET, 			payload_size);

		// Manufacture last byte of header (payload checksum)
		int checksum = 0;
		for (int i = 0; i < payload_size; i++)
			checksum += packet[i + HEADER_SIZE];
//		buffer[2] = (byte) (checksum & 0xff);
		byte[] crc_bytes = ByteUtils.intToBytes(checksum);
		System.arraycopy(crc_bytes, 0, packet, CRC_OFFSET, CRC_SIZE);
		
		return total_size;
	}

	// Unpacking is done in two stages. First the header ...
	// Return packet metadata
	public static PacketMetadata unpackHeader(byte[] buffer) {
		byte state = buffer[STATE_OFFSET];
		long timestamp = ByteUtils.bytesToLong(buffer, TIMESTAMP_OFFSET);
		int payload_length = ByteUtils.bytesToInt(buffer, PAYLOAD_LENGTH_OFFSET);
		PacketMetadata metadata = new PacketMetadata(state, timestamp, payload_length);
		return metadata;
	}

	// ... and then the payload
	// Return the payload data
	public static byte[] unpackPayloadAndVerifyChecksum(byte[] packet) {
		// Verify integrity of received data
		int payload_size = unpackHeader(packet).payload_length;
		int total_size = HEADER_SIZE + payload_size;
		int checksum = 0;
		for (int i = 0; i < payload_size; i++)
			checksum += packet[i + HEADER_SIZE];

		int crc = ByteUtils.bytesToInt(packet, CRC_OFFSET);
		if (crc != checksum)
			throw new Error("Payload checksum not verified");

		byte[] payload = new byte[payload_size];
		System.arraycopy(packet, PAYLOAD_OFFSET, payload, 0, payload_size);
		return payload;
	}
}