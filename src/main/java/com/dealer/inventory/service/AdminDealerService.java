package com.dealer.inventory.service;

import com.dealer.inventory.domain.SubscriptionType;
import com.dealer.inventory.repository.DealerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminDealerService {

    private final DealerRepository dealerRepository;

    /**
     * Counts dealers grouped by subscription across all tenants (global aggregate).
     */
    @Transactional(readOnly = true)
    public Map<String, Long> countBySubscriptionGlobal() {
        List<Object[]> rows = dealerRepository.countAllGroupedBySubscription();
        Map<String, Long> out = new LinkedHashMap<>();
        out.put(SubscriptionType.BASIC.name(), 0L);
        out.put(SubscriptionType.PREMIUM.name(), 0L);
        for (Object[] row : rows) {
            SubscriptionType type = (SubscriptionType) row[0];
            Long count = (Long) row[1];
            out.put(type.name(), count);
        }
        return out;
    }
}
