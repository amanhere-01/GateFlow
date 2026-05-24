package com.gateflow.authservice.exception;

public class TenantAlreadyExistsException extends RuntimeException {
    public TenantAlreadyExistsException(String email) {
        super("Tenant already registered with email: " + email);
    }
}