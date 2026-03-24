package com.dealer.inventory.repository;

import com.dealer.inventory.domain.SubscriptionType;
import com.dealer.inventory.domain.VehicleStatus;

import java.math.BigDecimal;

/**
 * Optional filters for {@code GET /vehicles}. All non-null fields are combined with <strong>AND</strong>
 * in {@link VehicleSpecifications#forTenantListing(String, VehicleListCriteria)}.
 */
public record VehicleListCriteria(
        String model,
        VehicleStatus status,
        BigDecimal priceMin,
        BigDecimal priceMax,
        SubscriptionType subscription
) {
    public static VehicleListCriteria of(
            String model,
            VehicleStatus status,
            BigDecimal priceMin,
            BigDecimal priceMax,
            SubscriptionType subscription
    ) {
        return new VehicleListCriteria(model, status, priceMin, priceMax, subscription);
    }
}
