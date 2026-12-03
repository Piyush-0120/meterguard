package com.meterguard.tenant.entity;

import com.meterguard.tenant.exception.InvalidTenantStateException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tenants")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, unique = true, length = 100, updatable = false)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TenantStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Prevent concurrent updates from silently overwriting tenant changes.
    @Version
    @Column(nullable = false)
    private Long version;

    public Tenant(String name,String slug){
        this.name = name;
        this.slug = slug;
        this.status = TenantStatus.ACTIVE;
    }

    @PrePersist
    private void onCreate(){
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void onUpdate(){
        this.updatedAt = Instant.now();
    }

    public void rename(String name){
        ensureNotArchived();
        this.name = name;
    }

    public void suspend(){
        ensureNotArchived();
        this.status = TenantStatus.SUSPENDED;
    }

    public void reactivate(){
        ensureNotArchived();
        this.status = TenantStatus.ACTIVE;
    }

    public void archive(){
        this.status = TenantStatus.ARCHIVED;
    }

    // Archived tenants are retained for historical records
    // but cannot be modified or reactivated.
    private void ensureNotArchived(){
        if(this.status == TenantStatus.ARCHIVED){
            throw new InvalidTenantStateException("Archived tenant cannot be modified");
        }
    }
}
