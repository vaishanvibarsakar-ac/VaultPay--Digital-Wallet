
package com.vaultpay;

import java.io.Console;
import java.security.SecureRandom;
import java.util.Scanner;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * CLI utility for generating and BCrypt-encoding passwords for local setup or database seeding.
 */
public class PasswordGenerator {

    private static final String PASSWORD_CHARS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+";
    private static final int DEFAULT_RANDOM_LENGTH = 16;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final PasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();

    public static void main(String[] args) {
        if (args.length > 0 && "--generate".equals(args[0])) {
            String generated = generateRandomPassword(DEFAULT_RANDOM_LENGTH);
            System.out.println("Generated Password: " + generated);
            System.out.println("Encoded Password: " + encode(generated));
            return;
        }

        String rawPassword = args.length > 0 ? args[0] : readPasswordFromInput();
        System.out.println("Encoded Password: " + encode(rawPassword));
    }

    /**
     * Encodes a raw password using BCrypt.
     */
    public static String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        return PASSWORD_ENCODER.encode(rawPassword);
    }

    /**
     * Generates a cryptographically random password of the given length.
     */
    public static String generateRandomPassword(int length) {
        if (length < 8) {
            throw new IllegalArgumentException("Password length must be at least 8");
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(PASSWORD_CHARS.charAt(SECURE_RANDOM.nextInt(PASSWORD_CHARS.length())));
        }
        return sb.toString();
    }

    private static String readPasswordFromInput() {
        Console console = System.console();
        if (console != null) {
            char[] chars = console.readPassword("Enter password to encode: ");
            if (chars == null || chars.length == 0) {
                throw new IllegalArgumentException("Password must not be blank");
            }
            return new String(chars);
        }

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter password to encode: ");
            if (!scanner.hasNextLine()) {
                throw new IllegalArgumentException("No password provided");
            }
            return scanner.nextLine();
        }
    }
}
