package com.dealer.inventory.repository;

import com.dealer.inventory.domain.Dealer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface DealerRepository extends JpaRepository<Dealer, UUID> {

    Page<Dealer> findByTenantId(String tenantId, Pageable pageable);

    Optional<Dealer> findByIdAndTenantId(UUID id, String tenantId);

    /**
     * Global aggregate across all tenants (see AdminDealerController documentation).
     */
    @Query("SELECT d.subscriptionType, COUNT(d) FROM Dealer d GROUP BY d.subscriptionType")
    java.util.List<Object[]> countAllGroupedBySubscription();
}
