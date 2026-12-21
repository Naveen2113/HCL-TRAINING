package com.hcl.assignment7.entity;

/**
 * Application roles used for Role-Based Access Control (RBAC).
 * Spring Security prefixes these with "ROLE_" when evaluating hasRole/hasAnyRole.
 */
public enum Role {
    ADMIN,
    STUDENT
}
