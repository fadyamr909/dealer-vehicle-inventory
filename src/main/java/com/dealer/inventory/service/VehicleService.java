package com.dealer.inventory.service;

import com.dealer.inventory.domain.Dealer;
import com.dealer.inventory.domain.SubscriptionType;
import com.dealer.inventory.domain.Vehicle;
import com.dealer.inventory.domain.VehicleStatus;
import com.dealer.inventory.dto.VehiclePatchRequestDTO;
import com.dealer.inventory.dto.VehicleRequestDTO;
import com.dealer.inventory.dto.VehicleResponseDTO;
import com.dealer.inventory.exception.ForbiddenException;
import com.dealer.inventory.exception.ResourceNotFoundException;
import com.dealer.inventory.mapper.VehicleMapper;
import com.dealer.inventory.repository.DealerRepository;
import com.dealer.inventory.repository.VehicleRepository;
import com.dealer.inventory.repository.VehicleSpecifications;
import com.dealer.inventory.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final DealerRepository dealerRepository;
    private final VehicleMapper vehicleMapper;

    @Transactional
    public VehicleResponseDTO create(VehicleRequestDTO request) {
        String tenant = TenantContext.requireTenantId();
        Dealer dealer = resolveDealerForTenant(request.getDealerId(), tenant);
        Vehicle entity = vehicleMapper.toEntity(request, tenant, dealer);
        Vehicle saved = vehicleRepository.save(entity);
        return vehicleMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public VehicleResponseDTO getById(UUID id) {
        String tenant = TenantContext.requireTenantId();
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        if (!vehicle.getTenantId().equals(tenant)) {
            throw new ForbiddenException("Cross-tenant access denied");
        }
        return vehicleMapper.toResponse(vehicle);
    }

    @Transactional(readOnly = true)
    public Page<VehicleResponseDTO> list(
            String model,
            VehicleStatus status,
            BigDecimal priceMin,
            BigDecimal priceMax,
            SubscriptionType subscription,
            Pageable pageable
    ) {
        String tenant = TenantContext.requireTenantId();
        Specification<Vehicle> spec = Specification.where(VehicleSpecifications.tenantId(tenant));
        if (model != null && !model.isBlank()) {
            spec = spec.and(VehicleSpecifications.modelContains(model));
        }
        if (status != null) {
            spec = spec.and(VehicleSpecifications.statusEquals(status));
        }
        if (priceMin != null) {
            spec = spec.and(VehicleSpecifications.priceAtLeast(priceMin));
        }
        if (priceMax != null) {
            spec = spec.and(VehicleSpecifications.priceAtMost(priceMax));
        }
        if (subscription != null) {
            spec = spec.and(VehicleSpecifications.dealerSubscription(subscription));
        }
        return vehicleRepository.findAll(spec, pageable).map(vehicleMapper::toResponse);
    }

    @Transactional
    public VehicleResponseDTO patch(UUID id, VehiclePatchRequestDTO patch) {
        String tenant = TenantContext.requireTenantId();
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        if (!vehicle.getTenantId().equals(tenant)) {
            throw new ForbiddenException("Cross-tenant access denied");
        }
        Dealer newDealer = null;
        if (patch.getDealerId() != null) {
            newDealer = resolveDealerForTenant(patch.getDealerId(), tenant);
        }
        vehicleMapper.applyPatch(vehicle, patch, newDealer);
        return vehicleMapper.toResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    public void delete(UUID id) {
        String tenant = TenantContext.requireTenantId();
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", id));
        if (!vehicle.getTenantId().equals(tenant)) {
            throw new ForbiddenException("Cross-tenant access denied");
        }
        vehicleRepository.delete(vehicle);
    }

    private Dealer resolveDealerForTenant(UUID dealerId, String tenant) {
        Dealer dealer = dealerRepository.findById(dealerId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer", dealerId));
        if (!dealer.getTenantId().equals(tenant)) {
            throw new ForbiddenException("Dealer belongs to another tenant");
        }
        return dealer;
    }
}
