package com.meterguard.tenant.exception;

public class DuplicateTenantSlugException extends RuntimeException {
    public DuplicateTenantSlugException(String slug) {
        super("Tenant already exists with slug: "+slug);
    }
}
