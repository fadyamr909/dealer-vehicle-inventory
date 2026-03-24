/**
 * API boundary types: request bodies, responses, and patch payloads exposed by controllers.
 * <p>
 * Controllers and their public service methods use these DTOs only — JPA {@link com.dealer.inventory.domain}
 * entities are mapped in the service/mapper layer and are never returned from REST endpoints.
 */
package com.dealer.inventory.dto;
