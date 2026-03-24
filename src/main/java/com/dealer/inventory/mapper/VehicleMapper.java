package com.dealer.inventory.mapper;

import com.dealer.inventory.domain.Dealer;
import com.dealer.inventory.domain.Vehicle;
import com.dealer.inventory.dto.VehiclePatchRequestDTO;
import com.dealer.inventory.dto.VehicleRequestDTO;
import com.dealer.inventory.dto.VehicleResponseDTO;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class VehicleMapper {

    public Vehicle toEntity(VehicleRequestDTO dto, String tenantId, Dealer dealer) {
        return Vehicle.builder()
                .id(UUID.randomUUID())
                .tenantId(tenantId)
                .dealer(dealer)
                .model(dto.getModel())
                .price(dto.getPrice())
                .status(dto.getStatus())
                .build();
    }

    public VehicleResponseDTO toResponse(Vehicle entity) {
        return VehicleResponseDTO.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .dealerId(entity.getDealer().getId())
                .model(entity.getModel())
                .price(entity.getPrice())
                .status(entity.getStatus())
                .build();
    }

    public void applyPatch(Vehicle entity, VehiclePatchRequestDTO patch, Dealer newDealerIfAny) {
        if (newDealerIfAny != null) {
            entity.setDealer(newDealerIfAny);
        }
        if (patch.getModel() != null) {
            entity.setModel(patch.getModel());
        }
        if (patch.getPrice() != null) {
            entity.setPrice(patch.getPrice());
        }
        if (patch.getStatus() != null) {
            entity.setStatus(patch.getStatus());
        }
    }
}
