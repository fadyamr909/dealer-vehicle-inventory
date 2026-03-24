package com.dealer.inventory.controller;

import com.dealer.inventory.dto.DealerPatchRequestDTO;
import com.dealer.inventory.dto.DealerRequestDTO;
import com.dealer.inventory.dto.DealerResponseDTO;
import com.dealer.inventory.service.DealerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/dealers")
@PreAuthorize("hasAnyRole('USER', 'GLOBAL_ADMIN')")
@Tag(name = "Dealers", description = "Tenant-scoped dealer CRUD. Requires HTTP Basic (**USER** or **GLOBAL_ADMIN**) and header **X-Tenant-Id**.")
@RequiredArgsConstructor
public class DealerController {

    private final DealerService dealerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DealerResponseDTO create(@Valid @RequestBody DealerRequestDTO request) {
        return dealerService.create(request);
    }

    @GetMapping("/{id}")
    public DealerResponseDTO getById(@PathVariable UUID id) {
        return dealerService.getById(id);
    }

    @GetMapping
    public Page<DealerResponseDTO> list(@PageableDefault(size = 20) Pageable pageable) {
        return dealerService.list(pageable);
    }

    @PatchMapping("/{id}")
    public DealerResponseDTO patch(@PathVariable UUID id, @Valid @RequestBody DealerPatchRequestDTO patch) {
        return dealerService.patch(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        dealerService.delete(id);
    }
}
