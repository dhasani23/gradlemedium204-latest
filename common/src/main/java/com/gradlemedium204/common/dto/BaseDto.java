package com.gradlemedium204.common.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Base class for all Data Transfer Objects providing common properties and functionality
 * Used as parent class for various DTOs across the application
 */
public abstract class BaseDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Unique identifier for the entity
     */
    private Long id;
    
    /**
     * Timestamp when the entity was created
     */
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when the entity was last updated
     */
    private LocalDateTime updatedAt;
    
    /**
     * Version number for optimistic locking
     */
    private Long version;
    
    /**
     * Default constructor
     */
    public BaseDto() {
        // Default constructor
    }
    
    /**
     * Constructor with id
     * @param id The entity identifier
     */
    public BaseDto(Long id) {
        this.id = id;
    }
    
    /**
     * Get entity identifier
     * @return The entity identifier
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set entity identifier
     * @param id The entity identifier
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get creation timestamp
     * @return Timestamp when entity was created
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Set creation timestamp
     * @param createdAt Timestamp when entity was created
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Get last update timestamp
     * @return Timestamp when entity was last updated
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Set last update timestamp
     * @param updatedAt Timestamp when entity was last updated
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Get entity version
     * @return Version number for optimistic locking
     */
    public Long getVersion() {
        return version;
    }
    
    /**
     * Set entity version
     * @param version Version number for optimistic locking
     */
    public void setVersion(Long version) {
        this.version = version;
    }
    
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        return result;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        BaseDto other = (BaseDto) obj;
        if (id == null) {
            return false;
        } else if (!id.equals(other.id))
            return false;
        return true;
    }
}