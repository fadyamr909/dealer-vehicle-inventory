package com.dealer.inventory.repository;

import com.dealer.inventory.domain.Dealer;
import com.dealer.inventory.domain.SubscriptionType;
import com.dealer.inventory.domain.Vehicle;
import com.dealer.inventory.domain.VehicleStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

/**
 * <strong>JPA Specification pattern</strong> for dynamic vehicle queries: each method returns a
 * {@link Specification}{@code <Vehicle>} that can be composed with {@link Specification#and}.
 * <p>
 * Tenant isolation is always applied first via {@link #tenantId(String)}. Listing uses
 * {@link #forTenantListing(String, VehicleListCriteria)} to combine {@code AND}:
 * optional model substring, status, <strong>price range</strong> ({@code priceMin}/{@code priceMax}),
 * and dealer {@link SubscriptionType} (see {@link #dealerSubscription(SubscriptionType)} — <strong>JOIN Vehicle → Dealer</strong>).
 */
public final class VehicleSpecifications {

    private VehicleSpecifications() {
    }

    public static Specification<Vehicle> tenantId(String tenantId) {
        return (root, query, cb) -> cb.equal(root.get("tenantId"), tenantId);
    }

    public static Specification<Vehicle> modelContains(String model) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("model")), "%" + model.trim().toLowerCase() + "%");
    }

    public static Specification<Vehicle> statusEquals(VehicleStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    /** Inclusive lower bound on {@code price}. */
    public static Specification<Vehicle> priceAtLeast(BigDecimal min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), min);
    }

    /** Inclusive upper bound on {@code price}. */
    public static Specification<Vehicle> priceAtMost(BigDecimal max) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), max);
    }

    /**
     * Single bound when both min and max are known (equivalent to {@code priceAtLeast AND priceAtMost}).
     */
    public static Specification<Vehicle> priceBetween(BigDecimal minInclusive, BigDecimal maxInclusive) {
        return (root, query, cb) -> cb.between(root.get("price"), minInclusive, maxInclusive);
    }

    /**
     * Special filter for {@code GET /vehicles?subscription=PREMIUM} (or BASIC): <strong>INNER JOIN</strong> from {@link Vehicle}
     * to {@link Dealer} on {@code dealer_id}, then filter {@code dealer.subscription_type}.
     * <p>
     * Also requires {@code dealer.tenant_id = vehicle.tenant_id} so the join stays tenant-consistent (defense in depth
     * alongside {@link #tenantId(String)}).
     */
    public static Specification<Vehicle> dealerSubscription(SubscriptionType subscriptionType) {
        return (root, query, cb) -> {
            Join<Vehicle, Dealer> dealer = root.join("dealer", JoinType.INNER);
            query.distinct(true);
            return cb.and(
                    cb.equal(dealer.get("subscriptionType"), subscriptionType),
                    cb.equal(dealer.get("tenantId"), root.get("tenantId"))
            );
        };
    }

    /**
     * Builds one composed specification: {@code tenantId AND (each optional filter)}.
     * All provided criteria are combined with logical <strong>AND</strong>.
     */
    public static Specification<Vehicle> forTenantListing(String tenantId, VehicleListCriteria c) {
        Specification<Vehicle> spec = Specification.where(tenantId(tenantId));
        if (c.model() != null && !c.model().isBlank()) {
            spec = spec.and(modelContains(c.model()));
        }
        if (c.status() != null) {
            spec = spec.and(statusEquals(c.status()));
        }
        if (c.priceMin() != null && c.priceMax() != null) {
            spec = spec.and(priceBetween(c.priceMin(), c.priceMax()));
        } else {
            if (c.priceMin() != null) {
                spec = spec.and(priceAtLeast(c.priceMin()));
            }
            if (c.priceMax() != null) {
                spec = spec.and(priceAtMost(c.priceMax()));
            }
        }
        if (c.subscription() != null) {
            spec = spec.and(dealerSubscription(c.subscription()));
        }
        return spec;
    }
}
