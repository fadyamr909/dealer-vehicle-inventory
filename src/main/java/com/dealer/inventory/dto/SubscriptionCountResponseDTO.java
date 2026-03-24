package com.dealer.inventory.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Response for {@code GET /admin/dealers/countBySubscription}: global dealer counts by subscription tier.
 */
@Schema(description = "Global counts of dealers per subscription type (keys BASIC / PREMIUM)")
public record SubscriptionCountResponseDTO(
        @JsonProperty("BASIC")
        @Schema(description = "Count of dealers with BASIC subscription", example = "0")
        long basic,

        @JsonProperty("PREMIUM")
        @Schema(description = "Count of dealers with PREMIUM subscription", example = "0")
        long premium
) {
}
