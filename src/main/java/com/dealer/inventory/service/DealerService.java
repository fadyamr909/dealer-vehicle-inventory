package com.dealer.inventory.service;

import com.dealer.inventory.domain.Dealer;
import com.dealer.inventory.dto.DealerPatchRequestDTO;
import com.dealer.inventory.dto.DealerRequestDTO;
import com.dealer.inventory.dto.DealerResponseDTO;
import com.dealer.inventory.exception.ForbiddenException;
import com.dealer.inventory.exception.ResourceNotFoundException;
import com.dealer.inventory.mapper.DealerMapper;
import com.dealer.inventory.repository.DealerRepository;
import com.dealer.inventory.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DealerService {

    private final DealerRepository dealerRepository;
    private final DealerMapper dealerMapper;

    @Transactional
    public DealerResponseDTO create(DealerRequestDTO request) {
        String tenant = TenantContext.requireTenantId();
        Dealer entity = dealerMapper.toEntity(request, tenant);
        Dealer saved = dealerRepository.save(entity);
        return dealerMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public DealerResponseDTO getById(UUID id) {
        String tenant = TenantContext.requireTenantId();
        Dealer dealer = dealerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer", id));
        if (!dealer.getTenantId().equals(tenant)) {
            throw new ForbiddenException("Cross-tenant access denied");
        }
        return dealerMapper.toResponse(dealer);
    }

    @Transactional(readOnly = true)
    public Page<DealerResponseDTO> list(Pageable pageable) {
        String tenant = TenantContext.requireTenantId();
        return dealerRepository.findByTenantId(tenant, pageable)
                .map(dealerMapper::toResponse);
    }

    @Transactional
    public DealerResponseDTO patch(UUID id, DealerPatchRequestDTO patch) {
        String tenant = TenantContext.requireTenantId();
        Dealer dealer = dealerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer", id));
        if (!dealer.getTenantId().equals(tenant)) {
            throw new ForbiddenException("Cross-tenant access denied");
        }
        dealerMapper.applyPatch(dealer, patch);
        return dealerMapper.toResponse(dealerRepository.save(dealer));
    }

    @Transactional
    public void delete(UUID id) {
        String tenant = TenantContext.requireTenantId();
        Dealer dealer = dealerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer", id));
        if (!dealer.getTenantId().equals(tenant)) {
            throw new ForbiddenException("Cross-tenant access denied");
        }
        dealerRepository.delete(dealer);
    }
}
