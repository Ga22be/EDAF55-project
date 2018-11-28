package util;

import java.nio.ByteBuffer;

public class ByteUtils {
    private static ByteBuffer long_buffer = ByteBuffer.allocate(Long.BYTES);
    private static ByteBuffer int_buffer = ByteBuffer.allocate(Integer.BYTES);

    public static byte[] longToBytes(long x) {
        long_buffer.putLong(0, x);
        return long_buffer.array();
    }

    public static long bytesToLong(byte[] bytes, int start, int length) {
    	long_buffer.put(bytes, 0, bytes.length);
    	long_buffer.flip();//need flip 
        return long_buffer.getLong();
    }
    
    public static byte[] intToBytes(int x) {
        int_buffer.putInt(0, x);
        return int_buffer.array();
    }

    public static int bytesToInt(byte[] bytes, int start, int length) {
    	int_buffer.put(bytes, 0, bytes.length);
    	int_buffer.flip();//need flip 
        return int_buffer.getInt();
    }
}