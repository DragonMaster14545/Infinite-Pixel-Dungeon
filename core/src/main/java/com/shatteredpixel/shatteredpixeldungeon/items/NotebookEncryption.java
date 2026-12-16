package com.shatteredpixel.shatteredpixeldungeon.items;

import com.badlogic.gdx.utils.Base64Coder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

public class NotebookEncryption {

    private static final int SALT = 12;
    private static final int NONCE = 12;
    private static final int MAC = 32;
    private static final int ROUNDS = 4000;

    private static byte[] sha(byte[]... parts) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (byte[] p : parts) md.update(p);
            return md.digest();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private static byte[] derive(String pass, byte[] salt, String label) {
        byte[] l = label.getBytes(StandardCharsets.UTF_8);
        byte[] p = pass.getBytes(StandardCharsets.UTF_8);
        byte[] k = sha(salt, p, l);
        for (int i = 0; i < ROUNDS; i++) k = sha(k, salt, p, l);
        return k;
    }

    private static byte[] stream(byte[] data, byte[] key, byte[] nonce) {
        byte[] out = new byte[data.length];
        int pos = 0;
        int counter = 0;
        while (pos < data.length) {
            byte[] block = sha(key, nonce, new byte[]{(byte) (counter >>> 24), (byte) (counter >>> 16), (byte) (counter >>> 8), (byte) counter});
            counter++;
            for (int i = 0; i < block.length && pos < data.length; i++, pos++) {
                out[pos] = (byte) (data[pos] ^ block[i]);
            }
        }
        return out;
    }

    public static String encrypt(String plain, String pass) {
        SecureRandom rnd = new SecureRandom();
        byte[] salt = new byte[SALT];
        byte[] nonce = new byte[NONCE];
        rnd.nextBytes(salt);
        rnd.nextBytes(nonce);
        byte[] encKey = derive(pass, salt, "enc");
        byte[] macKey = derive(pass, salt, "mac");
        byte[] cipher = stream(plain.getBytes(StandardCharsets.UTF_8), encKey, nonce);
        byte[] mac = sha(macKey, salt, nonce, cipher, macKey);
        byte[] all = new byte[SALT + NONCE + MAC + cipher.length];
        System.arraycopy(salt, 0, all, 0, SALT);
        System.arraycopy(nonce, 0, all, SALT, NONCE);
        System.arraycopy(mac, 0, all, SALT + NONCE, MAC);
        System.arraycopy(cipher, 0, all, SALT + NONCE + MAC, cipher.length);
        return new String(Base64Coder.encode(all));
    }

    public static String decrypt(String blob, String pass) {
        try {
            byte[] all = Base64Coder.decode(blob);
            if (all.length < SALT + NONCE + MAC) return null;
            byte[] salt = Arrays.copyOfRange(all, 0, SALT);
            byte[] nonce = Arrays.copyOfRange(all, SALT, SALT + NONCE);
            byte[] mac = Arrays.copyOfRange(all, SALT + NONCE, SALT + NONCE + MAC);
            byte[] cipher = Arrays.copyOfRange(all, SALT + NONCE + MAC, all.length);
            byte[] macKey = derive(pass, salt, "mac");
            if (!MessageDigest.isEqual(mac, sha(macKey, salt, nonce, cipher, macKey))) return null;
            byte[] encKey = derive(pass, salt, "enc");
            return new String(stream(cipher, encKey, nonce), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }
}
