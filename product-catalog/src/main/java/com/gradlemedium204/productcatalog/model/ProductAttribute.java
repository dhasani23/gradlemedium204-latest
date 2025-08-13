package com.gradlemedium204.productcatalog.model;

import com.gradlemedium204.common.entity.BaseEntity;

import javax.persistence.*;
import java.util.Objects;

/**
 * Entity representing dynamic product attributes like size, color, weight etc.
 * This class allows for flexible and extensible product attributes beyond the fixed schema.
 * Each attribute consists of a name, value, and data type for proper type conversion.
 */
@Entity
@Table(name = "product_attributes")
public class ProductAttribute extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "attribute_name", nullable = false, length = 100)
    private String attributeName;
    
    @Column(name = "attribute_value", nullable = false, length = 500)
    private String attributeValue;
    
    @Column(name = "data_type", nullable = false, length = 20)
    private String dataType;
    
    @Column(name = "is_searchable")
    private Boolean isSearchable = false;
    
    @Column(name = "is_filterable")
    private Boolean isFilterable = false;
    
    /**
     * Default constructor required by JPA
     */
    public ProductAttribute() {
    }
    
    /**
     * Constructor with required fields
     * 
     * @param product Associated product
     * @param attributeName Attribute name
     * @param attributeValue Attribute value
     * @param dataType Data type of the attribute
     */
    public ProductAttribute(Product product, String attributeName, String attributeValue, String dataType) {
        this.product = product;
        this.attributeName = attributeName;
        this.attributeValue = attributeValue;
        this.dataType = dataType;
    }
    
    /**
     * Get attribute ID
     * 
     * @return the attribute ID
     */
    public Long getId() {
        return super.getId();
    }
    
    /**
     * Get the product this attribute belongs to
     * 
     * @return the associated product
     */
    public Product getProduct() {
        return product;
    }
    
    /**
     * Set the product this attribute belongs to
     * 
     * @param product the product to associate with this attribute
     */
    public void setProduct(Product product) {
        this.product = product;
    }
    
    /**
     * Get attribute name
     * 
     * @return the attribute name
     */
    public String getAttributeName() {
        return attributeName;
    }
    
    /**
     * Set attribute name
     * 
     * @param attributeName the attribute name to set
     */
    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }
    
    /**
     * Get attribute value as string
     * 
     * @return the attribute value as string
     */
    public String getAttributeValue() {
        return attributeValue;
    }
    
    /**
     * Set attribute value
     * 
     * @param attributeValue the attribute value to set
     */
    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }
    
    /**
     * Get data type of this attribute
     * 
     * @return the data type
     */
    public String getDataType() {
        return dataType;
    }
    
    /**
     * Set data type of this attribute
     * 
     * @param dataType the data type to set (STRING, NUMBER, BOOLEAN, etc.)
     */
    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
    
    /**
     * Check if this attribute is searchable
     * 
     * @return true if searchable, false otherwise
     */
    public Boolean getIsSearchable() {
        return isSearchable;
    }
    
    /**
     * Set whether this attribute is searchable
     * 
     * @param isSearchable true if searchable, false otherwise
     */
    public void setIsSearchable(Boolean isSearchable) {
        this.isSearchable = isSearchable;
    }
    
    /**
     * Check if this attribute is filterable
     * 
     * @return true if filterable, false otherwise
     */
    public Boolean getIsFilterable() {
        return isFilterable;
    }
    
    /**
     * Set whether this attribute is filterable
     * 
     * @param isFilterable true if filterable, false otherwise
     */
    public void setIsFilterable(Boolean isFilterable) {
        this.isFilterable = isFilterable;
    }
    
    /**
     * Get attribute value converted to the appropriate data type
     * 
     * @return the attribute value converted to the appropriate Java type
     */
    public Object getTypedValue() {
        if (attributeValue == null) {
            return null;
        }
        
        try {
            switch (dataType.toUpperCase()) {
                case "STRING":
                    return attributeValue;
                case "NUMBER":
                    if (attributeValue.contains(".")) {
                        return Double.parseDouble(attributeValue);
                    } else {
                        return Long.parseLong(attributeValue);
                    }
                case "BOOLEAN":
                    return Boolean.parseBoolean(attributeValue);
                case "DATE":
                    // TODO: Implement proper date parsing based on application date format
                    return attributeValue;
                default:
                    // FIXME: Consider handling unknown data types more gracefully
                    return attributeValue;
            }
        } catch (NumberFormatException e) {
            // If parsing fails, return the original string value
            return attributeValue;
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ProductAttribute that = (ProductAttribute) o;
        return Objects.equals(product, that.product) &&
                Objects.equals(attributeName, that.attributeName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), product, attributeName);
    }
    
    @Override
    public String toString() {
        return "ProductAttribute{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getId() : null) +
                ", attributeName='" + attributeName + '\'' +
                ", attributeValue='" + attributeValue + '\'' +
                ", dataType='" + dataType + '\'' +
                '}';
    }
}