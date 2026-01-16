package com.ecom.orderservice;

import com.ecom.orderservice.client.ProductClient;
import com.ecom.orderservice.dto.OrderCreateRequest;
import com.ecom.orderservice.dto.OrderSummaryResponse;
import com.ecom.orderservice.entity.Order;
import com.ecom.orderservice.entity.OrderItem;
import com.ecom.orderservice.repository.OrderRepository;
import com.ecom.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
        import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

        import static org.junit.jupiter.api.Assertions.*;
        import static org.mockito.ArgumentMatchers.*;
        import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private ProductClient productClient;

    @InjectMocks private OrderService orderService;

    @Test
    void placeOrder_shouldSaveOrder_whenAllProductsOk() {
        OrderCreateRequest req = new OrderCreateRequest();
        req.setItems(Arrays.asList(item(1L, 2), item(2L, 1)));

        // reduce stock ok
        doNothing().when(productClient).reduceStock(eq(1L), anyMap());
        doNothing().when(productClient).reduceStock(eq(2L), anyMap());

        // product prices
        when(productClient.getProduct(1L)).thenReturn(mapPrice(100.0));
        when(productClient.getProduct(2L)).thenReturn(mapPrice(50.0));

        // save: return saved order (simulate id)
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(10L);
            return o;
        });

        Order saved = orderService.placeOrder("a@test.com", req);

        assertNotNull(saved);
        assertEquals("a@test.com", saved.getCustomerEmail());
        assertEquals("CONFIRMED", saved.getStatus());
        assertEquals(250.0, saved.getTotalAmount(), 0.0001); // 2*100 + 1*50
        assertEquals(2, saved.getItems().size());

        verify(productClient, times(1)).reduceStock(eq(1L), anyMap());
        verify(productClient, times(1)).reduceStock(eq(2L), anyMap());
        verify(productClient, times(1)).getProduct(1L);
        verify(productClient, times(1)).getProduct(2L);
        verify(productClient, never()).restoreStock(anyLong(), anyMap());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void placeOrder_shouldRestoreStock_forAlreadyProcessedItems_whenFailureHappens() {
        OrderCreateRequest req = new OrderCreateRequest();
        req.setItems(Arrays.asList(item(1L, 2), item(2L, 1)));

        // first reduce ok, second fails
        doNothing().when(productClient).reduceStock(eq(1L), anyMap());
        doThrow(new RuntimeException("Stock service down"))
                .when(productClient).reduceStock(eq(2L), anyMap());

        // when failure occurs, it should restore ONLY processed item(s) => productId 1
        doNothing().when(productClient).restoreStock(eq(1L), anyMap());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> orderService.placeOrder("a@test.com", req));
        assertTrue(ex.getMessage().toLowerCase().contains("down"));

        verify(productClient, times(1)).reduceStock(eq(1L), anyMap());
        verify(productClient, times(1)).reduceStock(eq(2L), anyMap());
        verify(productClient, times(1)).restoreStock(eq(1L), anyMap());
        verify(productClient, never()).restoreStock(eq(2L), anyMap());

        // no save should happen
        verify(orderRepository, never()).save(any(Order.class));
        // no getProduct should happen because it fails during reduce stage
        verify(productClient, never()).getProduct(anyLong());
    }

    @Test
    void summary_shouldCalculateTotalsCorrectly() {
        Order order = new Order();
        order.setId(5L);

        OrderItem i1 = new OrderItem();
        i1.setProductId(101L);
        i1.setQuantity(2);
        i1.setPriceAtPurchase(100.0);

        OrderItem i2 = new OrderItem();
        i2.setProductId(102L);
        i2.setQuantity(1);
        i2.setPriceAtPurchase(50.0);

        OrderItem i3 = new OrderItem();
        i3.setProductId(101L);
        i3.setQuantity(3);
        i3.setPriceAtPurchase(100.0);

        order.getItems().add(i1);
        order.getItems().add(i2);
        order.getItems().add(i3);

        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));

        OrderSummaryResponse resp = orderService.summary(5L);

        assertEquals(5L, resp.getOrderId().longValue());
        assertEquals(550.0, resp.getTotalAmount(), 0.0001); // (2+3)*100 + 1*50

        Map<Long, Integer> qtyByProduct = resp.getProductWiseQuantity();
        assertEquals(5, qtyByProduct.get(101L).intValue());
        assertEquals(1, qtyByProduct.get(102L).intValue());
    }

    private static OrderCreateRequest.Item item(Long productId, int qty) {
        OrderCreateRequest.Item i = new OrderCreateRequest.Item();
        i.setProductId(productId);
        i.setQuantity(qty);
        return i;
    }

    private static Map<String, Object> mapPrice(double price) {
        Map<String, Object> m = new HashMap<>();
        m.put("price", price);
        return m;
    }
}
