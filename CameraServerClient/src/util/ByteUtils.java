package util;

import java.nio.ByteBuffer;

public class ByteUtils {
    private static ByteBuffer long_buffer = ByteBuffer.allocate(Long.BYTES);
    private static ByteBuffer int_buffer = ByteBuffer.allocate(Integer.BYTES);

    // Convert a long into its byte-representation
    public synchronized static byte[] longToBytes(long x) {
        long_buffer.putLong(0, x);
        return long_buffer.array();
    }
    
    // Convert a byte representation of a long into a long
    public synchronized static long bytesToLong(byte[] bytes, int start) {
    	long_buffer.put(bytes, start, Long.BYTES);
    	long_buffer.flip();//need flip 
    	long toReturn = long_buffer.getLong();
    	long_buffer.clear();
        return toReturn;
    }
    
    // Convert an int into its byte-representation
    public synchronized static byte[] intToBytes(int x) {
        int_buffer.putInt(0, x);
        return int_buffer.array();
    }

    // Convert a byte representation of an int into an int
    public synchronized static int bytesToInt(byte[] bytes, int start) {
    	int_buffer.put(bytes, start, Integer.BYTES);
    	int_buffer.flip();//need flip
    	int toReturn = int_buffer.getInt();
    	int_buffer.clear();
        return toReturn;
    }
}