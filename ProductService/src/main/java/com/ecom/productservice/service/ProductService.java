package com.ecom.productservice.service;

import com.ecom.productservice.entity.Product;
import com.ecom.productservice.exception.InsufficientStockException;
import com.ecom.productservice.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public Product create(Product p) { return repo.save(p); }

    public Product get(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    public List<Product> all() { return repo.findAll(); }

    public Product update(Long id, Product req) {
        Product p = get(id);
        p.setName(req.getName());
        p.setDescription(req.getDescription());
        p.setPrice(req.getPrice());
        p.setStock(req.getStock());
        return repo.save(p);
    }

    public void delete(Long id) { repo.deleteById(id); }

    @Transactional
    public Product reduceStock(Long id, int qty) {
        Product p = get(id);
        if (p.getStock() < qty) {
            throw new InsufficientStockException("Insufficient stock for product " + id);
        }
        p.setStock(p.getStock() - qty);
        return p;
    }

    @Transactional
    public Product restoreStock(Long id, int qty) {
        Product p = get(id);
        p.setStock(p.getStock() + qty);
        return p;
    }
}
