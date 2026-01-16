package com.ecom.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(
        name = "productservice",
        url = "http://localhost:8081"
)
public interface ProductClient {

    @GetMapping("/products/{id}")
    Map<String, Object> getProduct(@PathVariable("id") Long productId);

    @PostMapping("/products/{id}/stock/reduce")
    void reduceStock(@PathVariable("id") Long productId,
                     @RequestBody Map<String, Integer> request);

    @PostMapping("/products/{id}/stock/restore")
    void restoreStock(@PathVariable("id") Long productId,
                      @RequestBody Map<String, Integer> request);
}
