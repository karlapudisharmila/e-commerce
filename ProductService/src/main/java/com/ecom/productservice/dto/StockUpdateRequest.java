package com.ecom.productservice.dto;

import javax.validation.constraints.NotNull;

public class StockUpdateRequest {
    @NotNull
    private Integer quantity; // quantity to reduce/restore

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
