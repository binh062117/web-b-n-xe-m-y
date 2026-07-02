package com.motosales.model;

import java.math.BigDecimal;

public class CartItem {
    private Motorcycle motorcycle;
    private int quantity;

    public CartItem(Motorcycle motorcycle, int quantity) {
        this.motorcycle = motorcycle;
        this.quantity = quantity;
    }

    public Motorcycle getMotorcycle() {
        return motorcycle;
    }

    public void setMotorcycle(Motorcycle motorcycle) {
        this.motorcycle = motorcycle;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getLineTotal() {
        return motorcycle.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
