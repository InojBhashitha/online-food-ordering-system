package com.foodorder.user.service;

import com.foodorder.user.model.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Service managing User CRUD operations, persistence (CSV), and authentication.
 * Demonstrates:
 * - Polymorphism via Method Overloading: login(email, password) vs login(phone, otp)
 * - Encapsulation of user list & OTP store
 * - Full CRUD (Create/Register, Read/View roles, Update profile, Delete account)
 */
public class UserService {
    private static final String DATA_FILE = "data/users.csv";
    private final List<User> users = new ArrayList<>();
    private final Map<String, Integer> otpStore = new HashMap<>();
    private final Random random = new Random();

    public UserService() {
        loadUsers();
        if (users.isEmpty()) {
            seedDefaultUsers();
        }
    }

    private void seedDefaultUsers() {
        users.add(new Admin("U100", "System Admin", "admin@food.com", "0771111111", "admin123"));
        users.add(new Customer("U101", "Inoj Bhashitha", "inoj@food.com", "0772222222", "pass123", "Colombo 07"));
        users.add(new DeliveryRider("U102", "Kasun Perera", "rider@food.com", "0773333333", "rider123", "WP-BC-4521"));
        saveUsers();
    }

    // --- Method Overloading (Compile-time Polymorphism) ---

    /**
     * Login Method 1: Authenticate using Email and Password.
     */
    public User login(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        String normalizedEmail = email.trim().toLowerCase();
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(normalizedEmail) && user.validatePassword(password)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Login Method 2 (Overloaded): Authenticate using Phone Number and integer OTP code.
     */
    public User login(String phone, int otp) {
        if (phone == null) {
            return null;
        }
        String normalizedPhone = phone.trim();
        Integer expectedOtp = otpStore.get(normalizedPhone);
        if (expectedOtp != null && expectedOtp == otp) {
            for (User user : users) {
                if (user.getPhone().equals(normalizedPhone)) {
                    otpStore.remove(normalizedPhone); // One-time use
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Generates a 4-digit OTP for an existing phone number (simulated SMS OTP for standalone app).
     */
    public int generateOtp(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a phone number.");
        }
        String normalizedPhone = phone.trim();
        boolean exists = users.stream().anyMatch(u -> u.getPhone().equals(normalizedPhone));
        if (!exists) {
            throw new IllegalArgumentException("No account registered with phone: " + normalizedPhone);
        }
        int otp = 1000 + random.nextInt(9000);
        otpStore.put(normalizedPhone, otp);
        return otp;
    }

    // --- CRUD Operations ---

    /**
     * CREATE: Register a new user of a specific role.
     */
    public User registerUser(String role, String name, String email, String phone, String rawPassword, String extraDetail) {
        String normalizedEmail = email != null ? email.trim().toLowerCase() : "";
        String normalizedPhone = phone != null ? phone.trim() : "";

        for (User existing : users) {
            if (existing.getEmail().equalsIgnoreCase(normalizedEmail)) {
                throw new IllegalArgumentException("Email is already registered.");
            }
            if (existing.getPhone().equals(normalizedPhone)) {
                throw new IllegalArgumentException("Phone number is already registered.");
            }
        }

        String id = "U" + (100 + users.size() + random.nextInt(900));
        User newUser;
        switch (role.toUpperCase()) {
            case "ADMIN":
                newUser = new Admin(id, name, email, phone, rawPassword);
                break;
            case "RIDER":
                newUser = new DeliveryRider(id, name, email, phone, rawPassword, extraDetail);
                break;
            case "CUSTOMER":
            default:
                newUser = new Customer(id, name, email, phone, rawPassword, extraDetail);
                break;
        }

        users.add(newUser);
        saveUsers();
        return newUser;
    }

    /**
     * READ: Return an unmodifiable view of all users.
     */
    public List<User> getAllUsers() {
        return Collections.unmodifiableList(users);
    }

    /**
     * READ: Find user by ID.
     */
    public User findById(String id) {
        for (User user : users) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    /**
     * UPDATE: Update user profile details (and optionally password or role-specific field).
     */
    public void updateProfile(String userId, String newName, String newEmail, String newPhone, String newPassword, String extraDetail) {
        User user = findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        for (User other : users) {
            if (!other.getId().equals(userId)) {
                if (other.getEmail().equalsIgnoreCase(newEmail.trim())) {
                    throw new IllegalArgumentException("Email is already used by another user.");
                }
                if (other.getPhone().equals(newPhone.trim())) {
                    throw new IllegalArgumentException("Phone number is already used by another user.");
                }
            }
        }

        user.setName(newName);
        user.setEmail(newEmail);
        user.setPhone(newPhone);
        if (newPassword != null && !newPassword.isBlank()) {
            user.setPassword(newPassword);
        }

        if (user instanceof Customer customer) {
            customer.setDeliveryAddress(extraDetail);
        } else if (user instanceof DeliveryRider rider) {
            rider.setVehicleNumber(extraDetail);
        }

        saveUsers();
    }

    /**
     * DELETE: Delete user by ID.
     */
    public boolean deleteUser(String userId) {
        boolean removed = users.removeIf(u -> u.getId().equals(userId));
        if (removed) {
            saveUsers();
        }
        return removed;
    }

    // --- File Persistence (Simple CSV) ---

    private void loadUsers() {
        Path path = Paths.get(DATA_FILE);
        if (!Files.exists(path)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 6) continue;

                String id = parts[0];
                String role = parts[1];
                String name = parts[2];
                String email = parts[3];
                String phone = parts[4];
                String passwordHash = parts[5];
                String extra = parts.length > 6 ? parts[6] : "";

                User user;
                switch (role.toUpperCase()) {
                    case "ADMIN":
                        user = new Admin(id, name, email, phone, passwordHash, true);
                        break;
                    case "RIDER":
                        user = new DeliveryRider(id, name, email, phone, passwordHash, extra, true);
                        break;
                    case "CUSTOMER":
                    default:
                        user = new Customer(id, name, email, phone, passwordHash, extra, true);
                        break;
                }
                users.add(user);
            }
        } catch (IOException e) {
            System.err.println("Failed to load users: " + e.getMessage());
        }
    }

    private void saveUsers() {
        Path path = Paths.get(DATA_FILE);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path)) {
                writer.write("# id|role|name|email|phone|passwordHash|extraDetail");
                writer.newLine();
                for (User u : users) {
                    String safeExtra = u.getExtraDetail().replace("|", " ");
                    String safeName = u.getName().replace("|", " ");
                    writer.write(String.join("|",
                            u.getId(),
                            u.getRoleName(),
                            safeName,
                            u.getEmail(),
                            u.getPhone(),
                            u.getPasswordHash(),
                            safeExtra
                    ));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to save users: " + e.getMessage());
        }
    }
}
