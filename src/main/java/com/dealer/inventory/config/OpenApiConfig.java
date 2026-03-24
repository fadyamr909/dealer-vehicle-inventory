package com.dealer.inventory.config;

import com.dealer.inventory.controller.DealerController;
import com.dealer.inventory.controller.VehicleController;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.ClassUtils;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI inventoryOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Inventory Module API")
                        .version("1.0.0")
                        .description("""
                                Multi-tenant **dealer** and **vehicle** inventory (modular monolith).

                                ### Authentication
                                All business endpoints use **HTTP Basic**. Click **Authorize** in Swagger UI and enter:
                                - `user` / `password` — role **USER** (tenant APIs only)
                                - `admin` / `password` — roles **GLOBAL_ADMIN** + **USER** (tenant APIs + admin)

                                ### Tenant isolation
                                Header **`X-Tenant-Id`** is **required** on every **`/dealers`** and **`/vehicles`** request.
                                If it is missing or blank, the API returns **400**. Data is always scoped to that tenant.

                                ### Roles (enforcement)
                                Enforced by Spring Security (`SecurityFilterChain` + `@PreAuthorize` on controllers). Role names: `com.dealer.inventory.security.Roles`.
                                | Role | Access |
                                |------|--------|
                                | **USER** | `/dealers`, `/vehicles` |
                                | **GLOBAL_ADMIN** | `/dealers`, `/vehicles`, `/admin/**` (admin is **GLOBAL_ADMIN** + **USER** in dev) |

                                ### Admin note
                                **`GET /admin/dealers/countBySubscription`** returns **global** counts across **all** tenants (not per-tenant). No `X-Tenant-Id` header.

                                ### Vehicle list filters
                                Query parameters on `GET /vehicles` are optional and combined with **AND**:
                                `model` (substring, case-insensitive), `status`, `priceMin`, `priceMax`, `subscription`.
                                **`subscription`** (e.g. `GET /vehicles?subscription=PREMIUM`): JPA Criteria **INNER JOIN** `Vehicle` → `Dealer` on `dealer_id`, filter `dealer.subscription_type`, scoped by `X-Tenant-Id`.
                                Use Spring `page`, `size`, `sort` for pagination (e.g. `sort=price,desc`).
                                """))
                .components(new Components()
                        .addSecuritySchemes("basicAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("HTTP Basic authentication (see top-level description for dev users).")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }

    /**
     * Documents the required {@code X-Tenant-Id} header on tenant-scoped controllers only.
     */
    @Bean
    public OperationCustomizer tenantHeaderOperationCustomizer() {
        return (operation, handlerMethod) -> {
            Class<?> beanType = ClassUtils.getUserClass(handlerMethod.getBeanType());
            if (DealerController.class.equals(beanType) || VehicleController.class.equals(beanType)) {
                operation.addParametersItem(new Parameter()
                        .in("header")
                        .name("X-Tenant-Id")
                        .required(true)
                        .description("Required. Tenant identifier for isolation. Missing or blank → **400**."));
            }
            return operation;
        };
    }
}
