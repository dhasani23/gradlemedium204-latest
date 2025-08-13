package com.gradlemedium204.common.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.MappedSuperclass;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Version;

import lombok.Data;

/**
 * Base entity class providing common fields and behavior for all domain entities.
 * This class implements common attributes like ID, creation timestamp, update timestamp,
 * and version for optimistic locking that are shared across all entity classes.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Data
@MappedSuperclass
public abstract class BaseEntity {
    
    /**
     * Unique identifier for the entity.
     * Uses auto-increment strategy for ID generation.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Timestamp when the entity was created.
     * This field is automatically set before the entity is persisted.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when the entity was last updated.
     * This field is automatically updated whenever the entity is modified.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * Version number for optimistic locking.
     * Helps prevent concurrent modifications by tracking entity versions.
     */
    @Version
    @Column(name = "version")
    private Long version;
    
    /**
     * JPA callback method executed before persisting a new entity.
     * Sets both createdAt and updatedAt timestamps to the current time.
     */
    @PrePersist
    protected void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        
        // Initialize version if not set
        if (this.version == null) {
            this.version = 1L;
        }
        
        // Additional pre-persist logic can be added here
    }
    
    /**
     * JPA callback method executed before updating an existing entity.
     * Updates the updatedAt timestamp to the current time.
     */
    @PreUpdate
    protected void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        
        // TODO: Consider adding audit logging for entity updates
        
        // FIXME: In a multi-tenant environment, ensure tenant context is maintained during updates
    }
    
    /**
     * Determines if this entity is new (not yet persisted).
     * 
     * @return true if the entity has not been persisted yet, false otherwise
     */
    public boolean isNew() {
        return this.id == null;
    }
}