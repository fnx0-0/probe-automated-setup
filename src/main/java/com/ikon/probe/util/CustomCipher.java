/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.util;

import com.ikon.probe.App;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class CustomCipher {
    private SecretKey secretKey;

    public CustomCipher(String token) {
        try {
            this.secretKey = this.generateSecretKey(token);
        } catch (Exception e) {
            App.logger.error(App.getStackTrace(e));
            return;
        }
    }

    private SecretKey generateSecretKey(String token) throws Exception {
        byte[] keyBytes = token.getBytes();
        return new SecretKeySpec(keyBytes, "AES");
    }

    public byte[] encryptData(Object data) throws Exception {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteArrayOutputStream);
        objectOutputStream.writeObject(data);
        objectOutputStream.close();
        byte[] serializedData = byteArrayOutputStream.toByteArray();
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(1, this.secretKey);
        return cipher.doFinal(serializedData);
    }

    public void writeEncryptedDataToFile(byte[] data, String fileName) throws IOException {
        try (FileOutputStream fileOutputStream = new FileOutputStream(fileName)) {
            fileOutputStream.write(data);
        }
    }

    public byte[] readEncryptedDataFromFile(String fileName) throws IOException {
        try (FileInputStream fileInputStream = new FileInputStream(fileName)) {
            byte[] data = new byte[fileInputStream.available()];
            fileInputStream.read(data);
            return data;
        }
    }

    public byte[] decryptData(byte[] encryptedData) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(2, this.secretKey);
        return cipher.doFinal(encryptedData);
    }
}
