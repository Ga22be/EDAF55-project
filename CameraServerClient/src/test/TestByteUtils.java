package test;

import util.ByteUtils;

import java.nio.ByteBuffer;

import javax.xml.bind.DatatypeConverter;

public class TestByteUtils {
	public static void main(String[] args) {
		long value = 4294967297L;
		System.out.println(value);
		byte[] bytes = ByteUtils.longToBytes(value);
		System.out.println(DatatypeConverter.printHexBinary(bytes));
		long newValue = ByteUtils.bytesToLong(bytes, 0);
		System.out.println(newValue);
		
		int value2 = 1294967296;
		System.out.println(value2);
		byte[] bytes2 = ByteUtils.intToBytes(value2);
		System.out.println(DatatypeConverter.printHexBinary(bytes2));
		long newValue2 = ByteUtils.bytesToInt(bytes2, 0);
		System.out.println(newValue2);
		
		byte[] longerBuffer = new byte[Long.BYTES * 4];
		System.arraycopy(bytes, 0, longerBuffer, Long.BYTES, bytes.length);
		System.out.println(DatatypeConverter.printHexBinary(longerBuffer));
		long time = ByteBuffer.wrap(bytes).getLong();
		System.out.println(time);
		long newLongerValue = ByteUtils.bytesToLong(longerBuffer, Long.BYTES);
		System.out.println(newLongerValue);
		
		
	}
}
