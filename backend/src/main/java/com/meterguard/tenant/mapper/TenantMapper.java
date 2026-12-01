package com.meterguard.tenant.mapper;

import com.meterguard.tenant.dto.TenantResponse;
import com.meterguard.tenant.entity.Tenant;

public final class TenantMapper {
    private TenantMapper(){

    }

    public static TenantResponse toResponse(Tenant tenant){
        return new TenantResponse(
                tenant.getId(),
                tenant.getName(),
                tenant.getSlug(),
                tenant.getStatus(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt()
        );
    }
}
