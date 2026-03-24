package com.dealer.inventory.controller;

import com.dealer.inventory.dto.SubscriptionCountResponseDTO;
import com.dealer.inventory.security.Roles;
import com.dealer.inventory.service.AdminDealerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin APIs (no {@code X-Tenant-Id} required).
 *
 * <p><strong>GET /admin/dealers/countBySubscription</strong> returns counts of dealers grouped by
 * {@link com.dealer.inventory.domain.SubscriptionType}. This is a <strong>global</strong> aggregate
 * across <strong>all tenants</strong> (not scoped to a single tenant).</p>
 */
@RestController
@RequestMapping("/admin/dealers")
@PreAuthorize("hasRole('" + Roles.GLOBAL_ADMIN + "')")
@Tag(name = "Admin", description = "Cross-tenant admin operations. Requires **GLOBAL_ADMIN** only. **No** `X-Tenant-Id` header.")
@RequiredArgsConstructor
public class AdminDealerController {

    private final AdminDealerService adminDealerService;

    /**
     * Global counts (all tenants). Requires {@code GLOBAL_ADMIN}.
     */
    /**
     * {@code GET /admin/dealers/countBySubscription} — global aggregate (SQL {@code GROUP BY subscription_type}).
     */
    @GetMapping(value = "/countBySubscription", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            operationId = "adminCountDealersBySubscription",
            summary = "GET /admin/dealers/countBySubscription — global counts by subscription",
            description = """
                    **Path:** `GET /admin/dealers/countBySubscription`
                    <br/>**Auth:** HTTP Basic with user having role **GLOBAL_ADMIN** only (no `X-Tenant-Id`).
                    <br/>**Response:** `SubscriptionCountResponseDTO` (`BASIC`, `PREMIUM`) — counts **all** dealers across tenants."""
    )
    public SubscriptionCountResponseDTO countBySubscription() {
        return adminDealerService.countBySubscriptionGlobal();
    }
}
