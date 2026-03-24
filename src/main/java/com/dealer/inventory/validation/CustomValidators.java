package com.dealer.inventory.validation;

import com.dealer.inventory.domain.Dealer;
import com.dealer.inventory.domain.Vehicle;
import com.dealer.inventory.exception.ForbiddenException;

/**
 * Shared validation helpers for tenant-scoped domain rules.
 */
public final class CustomValidators {

    private CustomValidators() {
    }

    public static void assertSameTenant(Dealer dealer, String expectedTenantId) {
        if (!dealer.getTenantId().equals(expectedTenantId)) {
            throw new ForbiddenException("Dealer does not belong to the current tenant");
        }
    }

    public static void assertSameTenant(String entityTenantId, String expectedTenantId, String message) {
        if (!entityTenantId.equals(expectedTenantId)) {
            throw new ForbiddenException(message);
        }
    }

    /**
     * Ensures denormalized {@code Vehicle.tenantId} stays aligned with {@code Vehicle.dealer.tenantId}.
     */
    public static void assertVehicleTenantMatchesDealer(Vehicle vehicle) {
        if (!vehicle.getTenantId().equals(vehicle.getDealer().getTenantId())) {
            throw new IllegalArgumentException("Vehicle tenant_id must match dealer tenant_id");
        }
    }
}
