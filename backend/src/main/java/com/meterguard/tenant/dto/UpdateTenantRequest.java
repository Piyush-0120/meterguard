package com.meterguard.tenant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTenantRequest (
        @NotBlank(message = "Tenant name is required")
        @Size(max = 150)
        String name
){}
