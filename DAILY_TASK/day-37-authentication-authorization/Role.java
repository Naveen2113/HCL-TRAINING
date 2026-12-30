package com.example.booksapi.model;

/**
 * Application authorization roles used for RBAC.
 */
public enum Role {
    USER,
    ADMIN;

    public String asAuthority() {
        return "ROLE_" + name();
    }
}
