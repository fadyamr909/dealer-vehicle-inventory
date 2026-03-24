package com.dealer.inventory;

import com.dealer.inventory.repository.DealerRepository;
import com.dealer.inventory.repository.VehicleRepository;
import com.dealer.inventory.security.TenantFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InventoryAcceptanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DealerRepository dealerRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @BeforeEach
    void clean() {
        vehicleRepository.deleteAll();
        dealerRepository.deleteAll();
    }

    @Test
    void missingTenantHeader_returns400() throws Exception {
        mockMvc.perform(get("/dealers")
                        .with(httpBasic("user", "password")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Missing X-Tenant-Id header"));
    }

    @Test
    void listDealers_withTenant_ok() throws Exception {
        mockMvc.perform(get("/dealers")
                        .header(TenantFilter.TENANT_HEADER, "tenant-a")
                        .with(httpBasic("user", "password")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCount_asUser_forbidden() throws Exception {
        mockMvc.perform(get("/admin/dealers/countBySubscription")
                        .with(httpBasic("user", "password")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCount_asGlobalAdmin_ok_andGlobalCounts() throws Exception {
        mockMvc.perform(post("/dealers")
                        .header(TenantFilter.TENANT_HEADER, "tenant-a")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("admin", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "D1",
                                "email", "d1@example.com",
                                "subscriptionType", "BASIC"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/dealers")
                        .header(TenantFilter.TENANT_HEADER, "tenant-b")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("admin", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "D2",
                                "email", "d2@example.com",
                                "subscriptionType", "PREMIUM"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/admin/dealers/countBySubscription")
                        .with(httpBasic("admin", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.BASIC").value(1))
                .andExpect(jsonPath("$.PREMIUM").value(1));
    }

    @Test
    void subscriptionPremium_onlyPremiumDealersInTenant() throws Exception {
        mockMvc.perform(post("/dealers")
                        .header(TenantFilter.TENANT_HEADER, "tenant-x")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("user", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Basic",
                                "email", "b@x.com",
                                "subscriptionType", "BASIC"
                        ))))
                .andExpect(status().isCreated());

        String body = mockMvc.perform(post("/dealers")
                        .header(TenantFilter.TENANT_HEADER, "tenant-x")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("user", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Prem",
                                "email", "p@x.com",
                                "subscriptionType", "PREMIUM"
                        ))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String premiumDealerId = objectMapper.readTree(body).get("id").asText();

        mockMvc.perform(post("/vehicles")
                        .header(TenantFilter.TENANT_HEADER, "tenant-x")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("user", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "dealerId", premiumDealerId,
                                "model", "SUV",
                                "price", 10000,
                                "status", "AVAILABLE"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/vehicles")
                        .header(TenantFilter.TENANT_HEADER, "tenant-x")
                        .param("subscription", "PREMIUM")
                        .with(httpBasic("user", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].model").value("SUV"));
    }

    @Test
    void crossTenantVehicleAccess_forbidden() throws Exception {
        mockMvc.perform(post("/dealers")
                        .header(TenantFilter.TENANT_HEADER, "tenant-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("user", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "A",
                                "email", "a@x.com",
                                "subscriptionType", "BASIC"
                        ))))
                .andExpect(status().isCreated());

        String dealerJson = mockMvc.perform(post("/dealers")
                        .header(TenantFilter.TENANT_HEADER, "tenant-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("user", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "B",
                                "email", "b@x.com",
                                "subscriptionType", "BASIC"
                        ))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        UUID dealerId = UUID.fromString(objectMapper.readTree(dealerJson).get("id").asText());

        String vehicleJson = mockMvc.perform(post("/vehicles")
                        .header(TenantFilter.TENANT_HEADER, "tenant-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("user", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "dealerId", dealerId.toString(),
                                "model", "X",
                                "price", 1000,
                                "status", "AVAILABLE"
                        ))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        UUID vehicleId = UUID.fromString(objectMapper.readTree(vehicleJson).get("id").asText());

        mockMvc.perform(get("/vehicles/" + vehicleId)
                        .header(TenantFilter.TENANT_HEADER, "tenant-2")
                        .with(httpBasic("user", "password")))
                .andExpect(status().isForbidden());
    }

    @Test
    void listVehicles_invalidPriceRange_returns400() throws Exception {
        mockMvc.perform(get("/vehicles")
                        .header(TenantFilter.TENANT_HEADER, "tenant-a")
                        .param("priceMin", "5000")
                        .param("priceMax", "1000")
                        .with(httpBasic("user", "password")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listVehicles_combinedFilters_andPriceRange() throws Exception {
        String premiumDealerJson = mockMvc.perform(post("/dealers")
                        .header(TenantFilter.TENANT_HEADER, "tenant-c")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("user", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Combo",
                                "email", "c@x.com",
                                "subscriptionType", "PREMIUM"
                        ))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        mockMvc.perform(post("/dealers")
                        .header(TenantFilter.TENANT_HEADER, "tenant-c")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("user", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Other",
                                "email", "o@x.com",
                                "subscriptionType", "BASIC"
                        ))))
                .andExpect(status().isCreated());

        UUID premiumDealerId = UUID.fromString(objectMapper.readTree(premiumDealerJson).get("id").asText());

        mockMvc.perform(post("/vehicles")
                        .header(TenantFilter.TENANT_HEADER, "tenant-c")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic("user", "password"))
                        .content(objectMapper.writeValueAsString(Map.of(
                                "dealerId", premiumDealerId.toString(),
                                "model", "Sedan-A",
                                "price", 15000,
                                "status", "AVAILABLE"
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/vehicles")
                        .header(TenantFilter.TENANT_HEADER, "tenant-c")
                        .param("model", "Sedan")
                        .param("status", "AVAILABLE")
                        .param("priceMin", "10000")
                        .param("priceMax", "20000")
                        .param("subscription", "PREMIUM")
                        .with(httpBasic("user", "password")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].model").value("Sedan-A"));
    }
}
