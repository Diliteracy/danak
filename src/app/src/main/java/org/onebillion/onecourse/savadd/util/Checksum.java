package org.onebillion.onecourse.savadd.util;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Saeid Farahi: Calculate checksum
 */
public final class Checksum {

    private Checksum() {
    }

    public static MessageDigest getDigest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Calculate checksum for the content a given file
     *
     * @param file   file
     * @param digest checksum type
     * @return checksum
     * @throws IOException IOException
     */
    public static String toString(File file, MessageDigest digest) throws IOException {
        InputStream is = new BufferedInputStream(new FileInputStream(file));

        calculate(is, digest);

        return toString(digest);
    }

    public static void calculate(File file, MessageDigest digest) throws IOException {
        InputStream is = new BufferedInputStream(new FileInputStream(file));

        calculate(is, digest);
    }

    private static void calculate(InputStream is, MessageDigest digest) throws IOException {
        byte[] buffer = new byte[512 * 1024];
        int bytesCount;

        while ((bytesCount = is.read(buffer)) != -1) {
            digest.update(buffer, 0, bytesCount);
        }

        is.close();
    }

    public static String toString(MessageDigest digest) {
        byte[] bytes = digest.digest();
        StringBuilder hashBuilder = new StringBuilder();

        for (byte aByte : bytes) {
            hashBuilder.append(Integer.toString((aByte & 0xff) + 0x100, 16).substring(1));
        }

        return hashBuilder.toString();
    }
}