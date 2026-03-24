package com.dealer.inventory.controller;

import com.dealer.inventory.service.AdminDealerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Admin APIs (no {@code X-Tenant-Id} required).
 *
 * <p><strong>GET /admin/dealers/countBySubscription</strong> returns counts of dealers grouped by
 * {@link com.dealer.inventory.domain.SubscriptionType}. This is a <strong>global</strong> aggregate
 * across <strong>all tenants</strong> (not scoped to a single tenant).</p>
 */
@RestController
@RequestMapping("/admin/dealers")
@Tag(name = "Admin", description = "Cross-tenant admin operations. Requires **GLOBAL_ADMIN** only. **No** `X-Tenant-Id` header.")
@RequiredArgsConstructor
public class AdminDealerController {

    private final AdminDealerService adminDealerService;

    /**
     * Global counts (all tenants). Requires {@code GLOBAL_ADMIN}.
     */
    @GetMapping("/countBySubscription")
    @Operation(
            summary = "Count dealers by subscription (global)",
            description = """
                    Returns counts keyed by `BASIC` and `PREMIUM`.
                    **Scope:** global across **all** tenants (not per-tenant)."""
    )
    @PreAuthorize("hasRole('GLOBAL_ADMIN')")
    public Map<String, Long> countBySubscription() {
        return adminDealerService.countBySubscriptionGlobal();
    }
}
