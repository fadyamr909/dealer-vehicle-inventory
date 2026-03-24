package com.dealer.inventory.controller;

import com.dealer.inventory.domain.SubscriptionType;
import com.dealer.inventory.domain.VehicleStatus;
import com.dealer.inventory.dto.VehiclePatchRequestDTO;
import com.dealer.inventory.dto.VehicleRequestDTO;
import com.dealer.inventory.dto.VehicleResponseDTO;
import com.dealer.inventory.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/vehicles")
@PreAuthorize("hasAnyRole('USER', 'GLOBAL_ADMIN')")
@Tag(name = "Vehicles", description = "Tenant-scoped vehicle CRUD and listing with filters. Requires HTTP Basic (**USER** or **GLOBAL_ADMIN**) and header **X-Tenant-Id**.")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponseDTO create(@Valid @RequestBody VehicleRequestDTO request) {
        return vehicleService.create(request);
    }

    @GetMapping("/{id}")
    public VehicleResponseDTO getById(@PathVariable UUID id) {
        return vehicleService.getById(id);
    }

    @GetMapping
    @Operation(
            summary = "List vehicles (Specification-based filters + pagination)",
            description = """
                    Dynamic query built with JPA **Specification** (`VehicleSpecifications.forTenantListing`): tenant scope **AND** optional
                    `model` **AND** `status` **AND** **price range** (`priceMin` / `priceMax`, inclusive; both may be used together) **AND** `subscription`.
                    If `priceMin` > `priceMax`, returns **400**.
                    Pagination: `page`, `size`, `sort` (e.g. `sort=price,desc`)."""
    )
    public Page<VehicleResponseDTO> list(
            @Parameter(description = "Substring match on model (case-insensitive)")
            @RequestParam(required = false) String model,
            @Parameter(description = "AVAILABLE or SOLD")
            @RequestParam(required = false) VehicleStatus status,
            @Parameter(description = "Minimum price (inclusive)")
            @RequestParam(required = false) BigDecimal priceMin,
            @Parameter(description = "Maximum price (inclusive)")
            @RequestParam(required = false) BigDecimal priceMax,
            @Parameter(
                    description = """
                            INNER JOIN Vehicle → Dealer; return vehicles whose dealer has this subscription (e.g. PREMIUM).
                            Tenant scope still applies via X-Tenant-Id."""
            )
            @RequestParam(required = false) SubscriptionType subscription,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return vehicleService.list(model, status, priceMin, priceMax, subscription, pageable);
    }

    @PatchMapping("/{id}")
    public VehicleResponseDTO patch(@PathVariable UUID id, @Valid @RequestBody VehiclePatchRequestDTO patch) {
        return vehicleService.patch(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        vehicleService.delete(id);
    }
}
