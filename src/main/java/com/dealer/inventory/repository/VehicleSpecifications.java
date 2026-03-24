package com.dealer.inventory.repository;

import com.dealer.inventory.domain.Dealer;
import com.dealer.inventory.domain.SubscriptionType;
import com.dealer.inventory.domain.Vehicle;
import com.dealer.inventory.domain.VehicleStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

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

    public static Specification<Vehicle> priceAtLeast(BigDecimal min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), min);
    }

    public static Specification<Vehicle> priceAtMost(BigDecimal max) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), max);
    }

    public static Specification<Vehicle> dealerSubscription(SubscriptionType subscriptionType) {
        return (root, query, cb) -> {
            Join<Vehicle, Dealer> dealer = root.join("dealer", JoinType.INNER);
            query.distinct(true);
            return cb.equal(dealer.get("subscriptionType"), subscriptionType);
        };
    }
}
