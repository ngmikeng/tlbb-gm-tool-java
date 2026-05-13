package com.tlbbgmtool.util;

public class DataUtil {

    // Convert byte array to int array (big-endian)
    public static int[] convertToPArray(byte[] pData) {
        int[] pArray = new int[pData.length / 4];
        for (int i = 0; i < pArray.length; i++) {
            pArray[i] = readInt(pData, i * 4);
        }
        return pArray;
    }

    // Convert int array to byte array (big-endian)
    public static byte[] convertToPData(int[] pArray) {
        byte[] pData = new byte[pArray.length * 4];
        for (int i = 0; i < pArray.length; i++) {
            writeData(pData, i * 4, pArray[i]);
        }
        return pData;
    }

    // Convert hex string (uppercase, no spaces) to byte array
    public static byte[] convertToPData(String hexText) {
        int len = hexText.length();
        byte[] pData = new byte[len / 2];
        for (int i = 0; i < pData.length; i++) {
            String hexNodeStr = hexText.substring(i * 2, i * 2 + 2);
            pData[i] = (byte) Integer.parseInt(hexNodeStr, 16);
        }
        return pData;
    }

    // Convert byte array to hex string (uppercase, no spaces)
    public static String convertToHex(byte[] pData) {
        StringBuilder sb = new StringBuilder(pData.length * 2);
        for (byte b : pData) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    // Helper: read int from byte array (big-endian)
    private static int readInt(byte[] data, int offset) {
        return ((data[offset] & 0xFF) << 24) |
               ((data[offset + 1] & 0xFF) << 16) |
               ((data[offset + 2] & 0xFF) << 8) |
               (data[offset + 3] & 0xFF);
    }

    // Helper: write int to byte array (big-endian)
    private static void writeData(byte[] data, int offset, int value) {
        data[offset]     = (byte) (value >> 24);
        data[offset + 1] = (byte) (value >> 16);
        data[offset + 2] = (byte) (value >> 8);
        data[offset + 3] = (byte) value;
    }

}