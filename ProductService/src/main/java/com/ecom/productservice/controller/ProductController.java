package com.ecom.productservice.controller;
import com.ecom.productservice.dto.StockUpdateRequest;
import com.ecom.productservice.entity.Product;
import com.ecom.productservice.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product p) {
        return ResponseEntity.ok(service.create(p));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @GetMapping
    public ResponseEntity<List<Product>> all() {
        return ResponseEntity.ok(service.all());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id, @RequestBody Product req) {
        return ResponseEntity.ok(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok("Deleted");
    }

    @PostMapping("/{id}/stock/reduce")
    public ResponseEntity<Product> reduce(@PathVariable Long id, @Validated @RequestBody StockUpdateRequest req) {
        return ResponseEntity.ok(service.reduceStock(id, req.getQuantity()));
    }

    @PostMapping("/{id}/stock/restore")
    public ResponseEntity<Product> restore(@PathVariable Long id, @Validated @RequestBody StockUpdateRequest req) {
        return ResponseEntity.ok(service.restoreStock(id, req.getQuantity()));
    }
}