package com.pawguard.model.person;

import com.pawguard.enums.Role;

/** Minimal session identity. Deliberately excludes email, phone, and password hash. */
public final class AuthenticatedUser {
    private final int id;
    private final String fullName;
    private final String username;
    private final Role role;

    public AuthenticatedUser(Person person) {
        this.id = person.getId();
        this.fullName = person.getFullName();
        this.username = person.getUsername();
        this.role = person.getRole();
    }
    public int getId() { return id; }
    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
}
