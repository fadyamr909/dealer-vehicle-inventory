package com.dealer.inventory.dto;

import com.dealer.inventory.domain.VehicleStatus;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.UUID;

@Value
@Builder
public class VehicleResponseDTO {
    UUID id;
    String tenantId;
    UUID dealerId;
    String model;
    BigDecimal price;
    VehicleStatus status;
}
