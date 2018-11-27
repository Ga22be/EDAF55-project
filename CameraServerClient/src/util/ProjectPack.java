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

	// Pack data into byte array buffer
	// Return packet
	public static byte[] pack(byte[] image, long timestamp, byte state) {
		// Randomize size of package
		int payload_size = image.length;
		int total_size = HEADER_SIZE + payload_size;

		byte[] packet = new byte[total_size];
		
		// Manufacture bytes of header		
		byte[] timestamp_bytes = ByteUtils.longToBytes(timestamp);
		byte[] payload_length_bytes = ByteUtils.intToBytes(image.length);

		// Set header to buffer
		packet[STATE_OFFSET] = state;
		System.arraycopy(timestamp_bytes, 		0, packet, TIMESTAMP_OFFSET, 		TIMESTAMP_SIZE);
		System.arraycopy(payload_length_bytes, 	0, packet, PAYLOAD_LENGTH_OFFSET, 	PAYLOAD_LENGTH_SIZE);
		System.arraycopy(image, 				0, packet, PAYLOAD_OFFSET, 			payload_size);

		// Manufacture last byte of header (payload checksum)
		int checksum = 0;
		for (int i = 0; i < total_size; i++)
			checksum += packet[i + HEADER_SIZE];
//		buffer[2] = (byte) (checksum & 0xff);
		byte[] crc_bytes = ByteUtils.intToBytes(checksum);
		System.arraycopy(crc_bytes, 0, packet, CRC_OFFSET, CRC_SIZE);
		
		return packet;
	}

	// Unpacking is done in two stages. First the header ...
	// Return number of bytes to read
	//TODO
	public static int unpackHeaderSize(byte[] buffer) {
		int hi = (buffer[0] & 0xff) << 8;
		int lo = buffer[1] & 0xff;
		int size = hi | lo;
		return size;
	}

	// ... and then the payload
	// TODO
	public static void unpackPayloadAndVerifyChecksum(byte[] buffer) {
		// Verify integrity of received data
		int size = unpackHeaderSize(buffer);
		int checksum = 0;
		for (int i = 0; i < size; i++)
			checksum += buffer[i + HEADER_SIZE];

		if (buffer[2] != (byte) (checksum & 0xff))
			throw new Error("Payload checksum not verified");

		// Also need to unpack...
	}
}