package com.dealer.inventory.security;

import com.dealer.inventory.exception.TenantMissingException;

/**
 * Holds the current request's tenant id from HTTP header {@code X-Tenant-Id} (see {@link TenantFilter#TENANT_HEADER}),
 * scoped to the request thread. Matches persisted {@code tenant_id} on {@link com.dealer.inventory.domain.Dealer}
 * and {@link com.dealer.inventory.domain.Vehicle}.
 */
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void setTenantId(String tenantId) {
        CURRENT.set(tenantId);
    }

    public static String getTenantIdOrNull() {
        return CURRENT.get();
    }

    public static String requireTenantId() {
        String id = CURRENT.get();
        if (id == null || id.isBlank()) {
            throw new TenantMissingException();
        }
        return id;
    }

    public static void clear() {
        CURRENT.remove();
    }
}
