package com.dealer.inventory.mapper;

import com.dealer.inventory.domain.Dealer;
import com.dealer.inventory.dto.DealerPatchRequestDTO;
import com.dealer.inventory.dto.DealerRequestDTO;
import com.dealer.inventory.dto.DealerResponseDTO;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DealerMapper {

    public Dealer toEntity(DealerRequestDTO dto, String tenantId) {
        return Dealer.builder()
                .id(UUID.randomUUID())
                .tenantId(tenantId)
                .name(dto.getName())
                .email(dto.getEmail())
                .subscriptionType(dto.getSubscriptionType())
                .build();
    }

    public DealerResponseDTO toResponse(Dealer entity) {
        return DealerResponseDTO.builder()
                .id(entity.getId())
                .tenantId(entity.getTenantId())
                .name(entity.getName())
                .email(entity.getEmail())
                .subscriptionType(entity.getSubscriptionType())
                .build();
    }

    public void applyPatch(Dealer entity, DealerPatchRequestDTO patch) {
        if (patch.getName() != null) {
            entity.setName(patch.getName());
        }
        if (patch.getEmail() != null) {
            entity.setEmail(patch.getEmail());
        }
        if (patch.getSubscriptionType() != null) {
            entity.setSubscriptionType(patch.getSubscriptionType());
        }
    }
}
