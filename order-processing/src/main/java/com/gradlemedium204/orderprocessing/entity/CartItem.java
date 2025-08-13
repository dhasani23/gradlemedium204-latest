package com.gradlemedium204.orderprocessing.entity;

import com.gradlemedium204.common.entity.BaseEntity;
import com.gradlemedium204.productcatalog.model.Product;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Cart item entity representing individual products in a shopping cart.
 * This class represents an individual product item with quantity and price
 * that has been added to a shopping cart.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Entity
@Table(name = "cart_items")
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class CartItem extends BaseEntity {

    /**
     * The product in the cart.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /**
     * Quantity of the product in the cart.
     */
    @Column(nullable = false)
    private int quantity;

    /**
     * Unit price of the product at the time it was added to the cart.
     * This might differ from the current product price due to price changes.
     */
    @Column(name = "unit_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal unitPrice;

    /**
     * Cart this item belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    /**
     * Date when the item was added to the cart.
     */
    @Column(name = "added_date", nullable = false)
    private LocalDateTime addedDate;

    /**
     * Subtotal price for this cart item (unit price * quantity).
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal subtotal;

    /**
     * Constructor with required fields.
     * 
     * @param product  the product to add to the cart
     * @param quantity the quantity of the product
     * @param unitPrice the unit price of the product
     * @param cart     the cart this item belongs to
     */
    public CartItem(Product product, int quantity, BigDecimal unitPrice, Cart cart) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.cart = cart;
        this.addedDate = LocalDateTime.now();
        calculateSubtotal();
    }

    /**
     * Gets the product in this cart item.
     * 
     * @return the product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Sets the product for this cart item.
     * 
     * @param product the product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Gets the quantity of the product in the cart.
     * 
     * @return the quantity
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Sets the quantity of the product in the cart and recalculates the subtotal.
     * 
     * @param quantity the quantity to set
     */
    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
        calculateSubtotal();
    }

    /**
     * Gets the unit price of the product.
     * 
     * @return the unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /**
     * Sets the unit price of the product.
     * 
     * @param unitPrice the unit price to set
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        calculateSubtotal();
    }

    /**
     * Gets the date when the item was added to the cart.
     * 
     * @return the added date
     */
    public LocalDateTime getAddedDate() {
        return addedDate;
    }

    /**
     * Sets the date when the item was added to the cart.
     * 
     * @param addedDate the added date to set
     */
    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }

    /**
     * Gets the subtotal for this cart item.
     * 
     * @return The subtotal
     */
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    /**
     * Sets the subtotal for this cart item.
     * 
     * @param subtotal The subtotal to set
     */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    /**
     * Gets the cart this item belongs to.
     * 
     * @return The cart
     */
    public Cart getCart() {
        return cart;
    }
    
    /**
     * Sets the cart this item belongs to.
     * 
     * @param cart The cart to set
     */
    public void setCart(Cart cart) {
        this.cart = cart;
    }

    /**
     * Gets the total price for this cart item (unit price * quantity).
     * 
     * @return the total price as BigDecimal
     */
    public BigDecimal getTotalPrice() {
        return calculateSubtotal();
    }

    /**
     * Calculates the subtotal for this cart item based on unit price and quantity.
     * 
     * @return the calculated subtotal
     */
    private BigDecimal calculateSubtotal() {
        if (unitPrice != null && quantity > 0) {
            subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        } else {
            subtotal = BigDecimal.ZERO;
        }
        return subtotal;
    }

    /**
     * Increments the quantity of this cart item by one.
     */
    public void incrementQuantity() {
        setQuantity(this.quantity + 1);
    }

    /**
     * Decrements the quantity of this cart item by one.
     * 
     * @return true if quantity is still greater than 0, false if quantity becomes 0
     */
    public boolean decrementQuantity() {
        if (this.quantity > 1) {
            setQuantity(this.quantity - 1);
            return true;
        } else {
            setQuantity(0);
            return false;
        }
    }

    /**
     * Pre-persist hook to initialize the cart item.
     * This works in conjunction with BaseEntity's prePersist method.
     */
    @PrePersist
    protected void onCreate() {
        if (addedDate == null) {
            addedDate = LocalDateTime.now();
        }
        calculateSubtotal();
        
        // FIXME: Ensure unit price is set properly if not provided
    }

    /**
     * Pre-update hook to ensure subtotal is recalculated.
     * This works in conjunction with BaseEntity's preUpdate method.
     */
    @PreUpdate
    protected void onUpdate() {
        calculateSubtotal();
        
        // TODO: Consider tracking price changes between cart updates
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        CartItem cartItem = (CartItem) o;
        return Objects.equals(cart, cartItem.cart) &&
               Objects.equals(product, cartItem.product);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), cart, product);
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getName() : "null") +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }
}