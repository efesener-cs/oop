package dev.efesener.oop;

import java.io.IOException;
import java.nio.file.*;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Account {
    private final Path file;

    Account(Path file) { this.file = file; }

    boolean needsSetup() { return Files.notExists(file); }

    private byte[] derive(String password, byte[] salt) throws GeneralSecurityException {
        var spec = new PBEKeySpec(password.toCharArray(), salt, 600_000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    void create(String name, String password) throws IOException, GeneralSecurityException {
        if (name.isBlank() || password.isBlank() || password.length() < 8)
            throw new IllegalArgumentException("Enter a username and a password of at least 8 characters.");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        var encoder = Base64.getEncoder();
        Files.writeString(file, name + "\n" + encoder.encodeToString(salt) + "\n"
                + encoder.encodeToString(derive(password, salt)), StandardOpenOption.CREATE_NEW);
    }

    boolean matches(String name, String password) throws IOException, GeneralSecurityException {
        var lines = Files.readAllLines(file);
        if (lines.size() != 3) throw new IOException("Invalid account file.");
        var decoder = Base64.getDecoder();
        return name.equals(lines.get(0)) && MessageDigest.isEqual(decoder.decode(lines.get(2)),
                derive(password, decoder.decode(lines.get(1))));
    }
}
