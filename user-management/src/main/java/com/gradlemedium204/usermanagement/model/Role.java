package com.gradlemedium204.usermanagement.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Table;

/**
 * Entity representing user roles for authorization and access control
 * This class defines the role-based permissions that can be assigned to users
 */
@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", unique = true, nullable = false, length = 50)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "role_authorities", joinColumns = @JoinColumn(name = "role_id"))
    @Column(name = "authority")
    private Set<String> authorities = new HashSet<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Default constructor
     */
    public Role() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Constructor with role name
     * 
     * @param name the name of the role
     */
    public Role(String name) {
        this.name = name;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Constructor with role name and description
     * 
     * @param name the name of the role
     * @param description the description of the role
     */
    public Role(String name, String description) {
        this.name = name;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Gets the unique identifier for the role
     * 
     * @return the role ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the unique identifier for the role
     * 
     * @param id the role ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the name of the role
     * 
     * @return the role name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the role
     * 
     * @param name the role name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the description of the role
     * 
     * @return the role description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the role
     * 
     * @param description the role description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the authorities/permissions associated with this role
     * 
     * @return the set of authorities
     */
    public Set<String> getAuthorities() {
        return authorities;
    }

    /**
     * Sets the authorities/permissions for this role
     * 
     * @param authorities the set of authorities to set
     */
    public void setAuthorities(Set<String> authorities) {
        this.authorities = authorities;
    }

    /**
     * Add a single authority to this role
     * 
     * @param authority the authority to add
     * @return true if the authority was added, false if it already existed
     */
    public boolean addAuthority(String authority) {
        return this.authorities.add(authority);
    }

    /**
     * Remove a single authority from this role
     * 
     * @param authority the authority to remove
     * @return true if the authority was removed, false if it didn't exist
     */
    public boolean removeAuthority(String authority) {
        return this.authorities.remove(authority);
    }

    /**
     * Gets the creation timestamp
     * 
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp
     * 
     * @param createdAt the creation timestamp to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Role role = (Role) o;
        
        // If we have IDs, compare by ID
        if (id != null && role.id != null) {
            return Objects.equals(id, role.id);
        }
        
        // Otherwise compare by name (business key)
        return Objects.equals(name, role.name);
    }

    @Override
    public int hashCode() {
        // Use ID if available, otherwise name as business key
        return id != null ? Objects.hash(id) : Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Role{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", authorities=" + authorities +
                ", createdAt=" + createdAt +
                '}';
    }
}