package com.dealer.inventory.service;

import com.dealer.inventory.domain.SubscriptionType;
import com.dealer.inventory.dto.SubscriptionCountResponseDTO;
import com.dealer.inventory.repository.DealerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDealerService {

    private final DealerRepository dealerRepository;

    /**
     * Counts dealers grouped by subscription across all tenants (global aggregate).
     */
    @Transactional(readOnly = true)
    public SubscriptionCountResponseDTO countBySubscriptionGlobal() {
        List<Object[]> rows = dealerRepository.countAllGroupedBySubscription();
        long basic = 0L;
        long premium = 0L;
        for (Object[] row : rows) {
            SubscriptionType type = (SubscriptionType) row[0];
            Long count = (Long) row[1];
            if (type == SubscriptionType.BASIC) {
                basic = count;
            } else if (type == SubscriptionType.PREMIUM) {
                premium = count;
            }
        }
        return new SubscriptionCountResponseDTO(basic, premium);
    }
}
