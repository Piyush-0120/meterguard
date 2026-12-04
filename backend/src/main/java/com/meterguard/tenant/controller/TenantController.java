package com.meterguard.tenant.controller;

import com.meterguard.common.dto.PageResponse;
import com.meterguard.common.exception.InvalidRequestException;
import com.meterguard.tenant.dto.CreateTenantRequest;
import com.meterguard.tenant.dto.TenantResponse;
import com.meterguard.tenant.dto.UpdateTenantRequest;
import com.meterguard.tenant.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    public ResponseEntity<TenantResponse> createTenant(@Valid @RequestBody CreateTenantRequest request){
        TenantResponse response = tenantService.createTenant(request);

        //Point the client to the newly created tenant resource
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantResponse> getTenantById(@PathVariable UUID id){
        return ResponseEntity.ok(tenantService.getTenantById(id));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<TenantResponse> getTenantBySlug(@PathVariable String slug){
        return ResponseEntity.ok(tenantService.getTenantBySlug(slug));
    }

    @GetMapping
    public ResponseEntity<PageResponse<TenantResponse>> getAllTenants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size){

        //Bound the page sie to prevent excessively large DB queries.
        if(page<0 || size <1 || size>100){
            throw new InvalidRequestException("Page must not be non-negative and size must be between 1 and 100");
        }

        // Use ID as a tie-breaker when creation timestamps are identical.
        // This keeps the ordering deterministic across pages.
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );
        return ResponseEntity.ok(
                PageResponse.from(
                        tenantService.getAllTenants(pageable)
                )
        );
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TenantResponse> updateTenant(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTenantRequest request){

        return  ResponseEntity.ok(tenantService.updateTenant(id, request));
    }

    @PostMapping("/{id}/suspend")
    public ResponseEntity<TenantResponse> suspendTenant(@PathVariable UUID id){
        return ResponseEntity.ok(tenantService.suspendTenant(id));
    }

    @PostMapping("/{id}/reactivate")
    public ResponseEntity<TenantResponse> reactivateTenant(@PathVariable UUID id){
        return ResponseEntity.ok(tenantService.reactivateTenant(id));
    }

    // archive rather than delete, since historical usage and
    // billing records must remain associated with the tenant
    @PostMapping("/{id}/archive")
    public ResponseEntity<TenantResponse> archiveTenant(@PathVariable UUID id){
        return ResponseEntity.ok(tenantService.archiveTenant(id));
    }
}
