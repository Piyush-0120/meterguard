package com.meterguard.tenant.service;

import com.meterguard.tenant.dto.CreateTenantRequest;
import com.meterguard.tenant.dto.TenantResponse;
import com.meterguard.tenant.entity.Tenant;
import com.meterguard.tenant.exception.DuplicateTenantSlugException;
import com.meterguard.tenant.exception.TenantNotFoundException;
import com.meterguard.tenant.mapper.TenantMapper;
import com.meterguard.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantService {

    private final TenantRepository tenantRepository;

    @Transactional
    public TenantResponse createTenant(CreateTenantRequest request){
        if(tenantRepository.existsBySlug(request.slug())){
            throw new DuplicateTenantSlugException(request.slug());
        }
        Tenant tenant = new Tenant(
                request.name(),
                request.slug()
        );
        Tenant savedTenant = tenantRepository.save(tenant);
        return TenantMapper.toResponse(savedTenant);
    }

    public TenantResponse getTenantById(UUID id){
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(()->
                        new TenantNotFoundException(id));
        return TenantMapper.toResponse(tenant);
    }

    public TenantResponse getTenantBySlug(String slug){
        Tenant tenant = tenantRepository.findBySlug(slug)
                .orElseThrow(()->
                        new TenantNotFoundException(slug));
        return TenantMapper.toResponse(tenant);
    }

    public Page<TenantResponse> getAllTenants(Pageable pageable){
        return tenantRepository.findAll(pageable)
                .map(TenantMapper::toResponse);
    }
}
