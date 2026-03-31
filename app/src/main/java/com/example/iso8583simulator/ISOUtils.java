package com.example.iso8583simulator;

import java.io.ByteArrayOutputStream;

public class ISOUtils {

    public static byte[] addTPDUAndLength(byte[] iso) throws Exception {

        // In ISOUtils.java
        byte[] tpdu = hexStringToByteArray("6000150000");

        int totalLen = tpdu.length + iso.length;

        byte[] len = new byte[2];
        len[0] = (byte) (totalLen >> 8);
        len[1] = (byte) (totalLen);

        ByteArrayOutputStream out = new ByteArrayOutputStream();    // [ length ][ tpdu ][ iso8583 data ]
        out.write(len);
        out.write(tpdu);
        out.write(iso);

        return out.toByteArray();
    }

    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();

        if (len % 2 != 0) {
            throw new IllegalArgumentException("Invalid hex string");
        }

        byte[] data = new byte[len / 2];

        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) (
                    (Character.digit(s.charAt(i), 16) << 4)
                            + Character.digit(s.charAt(i + 1), 16)
            );
        }

        return data;
    }

    static String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder();

        for (byte b : bytes) {
            hex.append(String.format("%02X", b));   // for logs
        }

        return hex.toString();
    }
}