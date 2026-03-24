package com.dealer.inventory.security;

/**
 * Role names for Spring Security (used with {@code hasRole} / {@code hasAnyRole}; authorities are stored as {@code ROLE_*}).
 */
public final class Roles {

    /** Tenant-scoped inventory APIs ({@code /dealers}, {@code /vehicles}). */
    public static final String USER = "USER";

    /** Cross-tenant admin APIs ({@code /admin/**}). Implies broad access; assign sparingly. */
    public static final String GLOBAL_ADMIN = "GLOBAL_ADMIN";

    private Roles() {
    }
}
