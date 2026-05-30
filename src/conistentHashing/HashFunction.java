package conistentHashing;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class HashFunction {
    public long hash(Object key) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(key.toString().getBytes());

            // Take first 4 bytes and convert to unsigned 32-bit int
            return ByteBuffer.wrap(digest).getInt() & 0xFFFFFFFFL;

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 not available", e);
        }
    }
}
