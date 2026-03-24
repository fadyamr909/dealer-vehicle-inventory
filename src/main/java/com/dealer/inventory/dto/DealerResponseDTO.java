package com.dealer.inventory.dto;

import com.dealer.inventory.domain.SubscriptionType;
import lombok.Builder;
import lombok.Value;

import java.util.UUID;

@Value
@Builder
public class DealerResponseDTO {
    UUID id;
    String tenantId;
    String name;
    String email;
    SubscriptionType subscriptionType;
}
