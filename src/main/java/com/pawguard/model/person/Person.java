package com.pawguard.model.person;

import com.pawguard.enums.Role;
import java.util.List;
import java.util.Objects;
import com.pawguard.exception.InvalidInputException;

/** Kelas abstrak pengguna sistem. (Nazhif) */
public abstract class Person {
    private int id;
    private String fullName;
    private String email;
    private String phone;
    private String username;
    private String passwordHash;

    protected Person(int id, String fullName, String email, String phone, String username, String passwordHash) {
        this.id = id;
        setFullName(fullName);
        setEmail(email);
        this.phone = phone;
        setUsername(username);
        this.passwordHash = passwordHash;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) throw new InvalidInputException("Nama wajib diisi");
        this.fullName = fullName.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) throw new InvalidInputException("Email tidak valid");
        this.email = email.trim();
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUsername() { return username; }
    public void setUsername(String username) {
        if (username == null || username.isBlank()) throw new InvalidInputException("Username wajib diisi");
        this.username = username.trim();
    }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    /** Memeriksa password mentah terhadap hash tersimpan. */
    public boolean verifyPassword(String rawPassword) {
        return com.pawguard.service.PasswordHasher.verify(rawPassword, passwordHash);
    }

    public abstract Role getRole();

    public abstract List<String> getAccessibleMenus();

    @Override
    public String toString() { return getRole() + ": " + fullName + " (" + username + ")"; }
}
