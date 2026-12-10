package com.foodorder.user.model;

import javax.swing.JPanel;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * Abstract base class representing a system user.
 * Demonstrates:
 * - Abstraction (abstract class + abstract methods)
 * - Encapsulation (private fields, password hashing & validation)
 */
public abstract class User {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;

    public User(String id, String name, String email, String phone, String rawOrHashedPassword, boolean isAlreadyHashed) {
        this.id = id;
        setName(name);
        setEmail(email);
        setPhone(phone);
        if (isAlreadyHashed) {
            this.passwordHash = rawOrHashedPassword;
        } else {
            setPassword(rawOrHashedPassword);
        }
    }

    public User(String id, String name, String email, String phone, String rawPassword) {
        this(id, name, email, phone, rawPassword, false);
    }

    // --- Polymorphic methods (Overridden by each role subclass) ---
    public abstract String getRoleName();

    public abstract List<String> getPermissions();

    public abstract JPanel getDashboardView();

    // --- Encapsulation: Private password hashing & validation ---
    private static String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    public void setPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters long.");
        }
        this.passwordHash = hashPassword(rawPassword);
    }

    public boolean validatePassword(String rawPassword) {
        if (rawPassword == null) {
            return false;
        }
        return this.passwordHash.equals(hashPassword(rawPassword));
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    // --- Encapsulated Getters & Setters with Validation ---
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().length() < 7) {
            throw new IllegalArgumentException("Phone number must be at least 7 digits.");
        }
        this.phone = phone.trim();
    }

    /**
     * Extra role-specific attribute stored in CSV (e.g., delivery address or vehicle number).
     */
    public String getExtraDetail() {
        return "";
    }
}
