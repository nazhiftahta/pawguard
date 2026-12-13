package com.pawguard.service;

import com.pawguard.enums.Role;
import com.pawguard.model.person.Adopter;
import com.pawguard.model.person.Person;
import com.pawguard.model.person.Veterinarian;
import com.pawguard.model.person.Volunteer;
import com.pawguard.repository.UserRepository;
import java.util.Locale;

/** Authentication use cases. Public registration always creates an ADOPTER. */
public final class AuthenticationService {
    private final UserRepository users;
    public AuthenticationService(UserRepository users) { this.users = users; }

    public Person authenticate(String username, String password) {
        if (username == null || password == null) return null;
        Person user = users.findByUsername(username.trim().toLowerCase(Locale.ROOT));
        if (user == null || !user.verifyPassword(password)) return null;
        if (!user.getPasswordHash().startsWith("pbkdf2$") && password.length() >= 10) {
            user.setPasswordHash(PasswordHasher.hash(password));
            users.update(user); // transparently upgrade a legacy SHA-256 hash after successful login
        }
        return user;
    }

    public Adopter registerAdopter(String name, String email, String phone, String username, String password) {
        if (password == null || password.length() < 10) throw new IllegalArgumentException("Password minimal 10 karakter.");
        String normalizedUsername = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        if (!normalizedUsername.matches("[a-z0-9._-]{4,40}"))
            throw new IllegalArgumentException("Username 4–40 karakter; gunakan huruf kecil, angka, titik, garis bawah, atau tanda hubung.");
        if (users.findByUsername(normalizedUsername) != null) throw new IllegalArgumentException("Username sudah digunakan.");
        Adopter adopter = new Adopter(0, name, email, phone, normalizedUsername, PasswordHasher.hash(password));
        users.save(adopter);
        return adopter;
    }

    /** Staff roles are provisioned by an authenticated admin, never by public registration. */
    public Person createStaff(Role role, String name, String email, String phone, String username,
                              String password, String staffDetail) {
        if (role != Role.VET && role != Role.VOLUNTEER)
            throw new IllegalArgumentException("Admin hanya dapat membuat akun dokter hewan atau relawan.");
        if (password == null || password.length() < 10) throw new IllegalArgumentException("Password awal minimal 10 karakter.");
        String normalized = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("[a-z0-9._-]{4,40}")) throw new IllegalArgumentException("Username harus 4–40 karakter.");
        if (users.findByUsername(normalized) != null) throw new IllegalArgumentException("Username sudah digunakan.");
        String hash = PasswordHasher.hash(password);
        Person staff = role == Role.VET
                ? new Veterinarian(0, name, email, phone, normalized, hash, requiredDetail(staffDetail, "Nomor izin praktik"), "Umum")
                : new Volunteer(0, name, email, phone, normalized, hash, requiredDetail(staffDetail, "Ketersediaan"));
        users.save(staff);
        return staff;
    }

    private static String requiredDetail(String value, String label) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(label + " wajib diisi.");
        return value.trim();
    }

    /** Optional one-time bootstrap for the first admin; never exposed as public registration. */
    public void createBootstrapAdminIfConfigured() {
        String username = System.getenv("PAWGUARD_BOOTSTRAP_ADMIN_USER");
        String password = System.getenv("PAWGUARD_BOOTSTRAP_ADMIN_PASSWORD");
        if (username == null || username.isBlank() || password == null || password.length() < 10) return;
        username = username.trim().toLowerCase(Locale.ROOT);
        if (users.findByUsername(username) == null) {
            com.pawguard.model.person.Admin admin = new com.pawguard.model.person.Admin(
                    0, "Pengelola Shelter", "admin@pawguard.local", null, username,
                    PasswordHasher.hash(password), "PG-ADMIN-01");
            users.save(admin);
        }
    }
}
