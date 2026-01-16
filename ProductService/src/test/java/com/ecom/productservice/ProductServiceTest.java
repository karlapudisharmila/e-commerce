package com.ecom.productservice;

import com.ecom.productservice.entity.Product;
import com.ecom.productservice.exception.InsufficientStockException;
import com.ecom.productservice.repository.ProductRepository;
import com.ecom.productservice.service.ProductService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
        import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ProductServiceTest {

    @Mock private ProductRepository repo;
    @InjectMocks private ProductService service;

    @Test(expected = InsufficientStockException.class)
    public void reduceStock_shouldFail_whenInsufficient() {
        Product p = new Product();
        p.setId(1L);
        p.setStock(1);

        when(repo.findById(1L)).thenReturn(Optional.of(p));

        service.reduceStock(1L, 2);
    }
}
