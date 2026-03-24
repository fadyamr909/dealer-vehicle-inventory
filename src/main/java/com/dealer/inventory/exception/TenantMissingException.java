package com.dealer.inventory.exception;

public class TenantMissingException extends RuntimeException {

    public TenantMissingException() {
        super("Missing X-Tenant-Id header");
    }
}
