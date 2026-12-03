package com.meterguard.tenant.service;

import com.meterguard.tenant.dto.CreateTenantRequest;
import com.meterguard.tenant.dto.TenantResponse;
import com.meterguard.tenant.dto.UpdateTenantRequest;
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
        // Fail early for existing slugs. The database unique constraint
        // remains the final safeguard against concurrent registrations.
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
        return TenantMapper.toResponse(findTenantOrThrow(id));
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

    @Transactional
    public TenantResponse updateTenant(UUID id, UpdateTenantRequest request){
        Tenant tenant = findTenantOrThrow(id);
        tenant.rename(request.name());
        // Flush before mapping so the response includes the updated
        // timestamp populated by the entity lifecycle callback.
        tenantRepository.flush();
        return TenantMapper.toResponse(tenant);
    }

    //suspend tenant
    @Transactional
    public TenantResponse suspendTenant(UUID id){
        Tenant tenant = findTenantOrThrow(id);
        tenant.suspend();
        tenantRepository.flush();
        return TenantMapper.toResponse(tenant);
    }

    //reactivate tenant
    @Transactional
    public TenantResponse reactivateTenant(UUID id){
        Tenant tenant = findTenantOrThrow(id);
        tenant.reactivate();
        tenantRepository.flush();
        return TenantMapper.toResponse(tenant);
    }

    // archive tenant
    @Transactional
    public TenantResponse archiveTenant(UUID id){
        Tenant tenant = findTenantOrThrow(id);
        tenant.archive();
        tenantRepository.flush();
        return TenantMapper.toResponse(tenant);
    }

    private Tenant findTenantOrThrow(UUID id) {
        return tenantRepository.findById(id)
                .orElseThrow(() ->
                        new TenantNotFoundException(id));
    }
}
