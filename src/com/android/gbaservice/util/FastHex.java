package com.android.gbaservice.util;

public class FastHex {

    private FastHex() {
        super();
    }

    public static String toStrUp(byte[] data) {

        final StringBuffer builder = new StringBuffer();

        for (byte dataByteI : data) {
            builder.append(String.format("%02x", dataByteI));
        }

        return builder.toString();
    }

    public static String toStrLo(byte[] data) {

        final StringBuffer builder = new StringBuffer();

        for (byte dataByteI : data) {
            builder.append(String.format("%02x", dataByteI));
        }

        return builder.toString();
    }

    public static byte[] toBytes(String hexStr) {

        int len = hexStr.length();
        byte data[] = new byte[len/2];

        for (int i = 0; i < len; i += 2 ) {
            data[i/2] = (byte) ( (Character.digit(hexStr.charAt(i), 16) << 4 )
                + Character.digit(hexStr.charAt(i+1), 16) );
        }

        return data;
    }
/*
    static byte chToByte(char ch) {
        byte bDecim = 0;

        try {
            bDecim = (byte)Integer.parseInt(Character.toString(ch),16);
        } catch(NumberFormatException e) {
            e.printStackTrace();
        }
        return bDecim;

    }
*/
}
