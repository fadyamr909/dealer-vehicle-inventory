package com.dealer.inventory.dto;

import com.dealer.inventory.domain.VehicleStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class VehicleRequestDTO {

    @NotNull
    private UUID dealerId;

    @NotBlank
    private String model;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;

    @NotNull
    private VehicleStatus status;
}
