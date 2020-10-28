package org.kcis.savaddcks;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Main {

    public static void main(String[] args) {
//        final String filePath = "/mnt/076b63f7-3dd9-4aca-8b5a-332d6afdb2f6/Dropbox/Apps/savadd/main-7.zip";
        try {
            if (args.length == 0) {
                System.out.println("Pass the file address");
                return;
            }
            String filePath = args[0];
            String cks = Checksum.toString(new File(filePath), MessageDigest.getInstance("SHA-256"));
            System.out.println(cks);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }
}

