package com.ecom.orderservice.dto;

import java.util.List;
import java.util.Map;

public class OrderSummaryResponse {
    private Long orderId;
    private Double totalAmount;
    private Map<Long, Integer> productWiseQuantity;


    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Map<Long, Integer> getProductWiseQuantity() {
        return productWiseQuantity;
    }

    public void setProductWiseQuantity(Map<Long, Integer> productWiseQuantity) {
        this.productWiseQuantity = productWiseQuantity;
    }

}

