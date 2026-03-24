package com.dealer.inventory.dto;

import com.dealer.inventory.domain.VehicleStatus;
import jakarta.validation.constraints.DecimalMin;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class VehiclePatchRequestDTO {

    private UUID dealerId;
    private String model;

    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;
    private VehicleStatus status;
}
