package com.dealer.inventory.dto;

import com.dealer.inventory.domain.SubscriptionType;
import jakarta.validation.constraints.Email;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealerPatchRequestDTO {

    private String name;

    @Email
    private String email;
    private SubscriptionType subscriptionType;
}
