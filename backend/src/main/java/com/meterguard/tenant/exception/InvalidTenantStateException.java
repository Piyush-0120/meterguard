package com.meterguard.tenant.exception;

public class InvalidTenantStateException extends RuntimeException {
    public InvalidTenantStateException(String message) {
        super(message);
    }
}
