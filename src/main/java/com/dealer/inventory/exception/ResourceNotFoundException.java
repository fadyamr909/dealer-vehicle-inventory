package com.dealer.inventory.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, UUID id) {
        super("%s not found: %s".formatted(resource, id));
    }
}
