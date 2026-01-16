package com.ecom.orderservice.service;

import com.ecom.orderservice.client.ProductClient;
import com.ecom.orderservice.dto.OrderCreateRequest;
import com.ecom.orderservice.dto.OrderSummaryResponse;
import com.ecom.orderservice.entity.Order;
import com.ecom.orderservice.entity.OrderItem;
import com.ecom.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    public OrderService(OrderRepository orderRepository, ProductClient productClient) {
        this.orderRepository = orderRepository;
        this.productClient = productClient;
    }

    @Transactional
    public Order placeOrder(String email, OrderCreateRequest req) {

        List<OrderCreateRequest.Item> processed = new ArrayList<>();

        try {
            for (OrderCreateRequest.Item item : req.getItems()) {
                productClient.reduceStock(
                        item.getProductId(),
                        Collections.singletonMap("quantity", item.getQuantity())
                );
                processed.add(item);
            }

            Order order = new Order();
            order.setCustomerEmail(email);
            order.setStatus("CONFIRMED");

            double total = 0;

            for (OrderCreateRequest.Item item : req.getItems()) {
                Map<String, Object> product =
                        productClient.getProduct(item.getProductId());

                Double price = ((Number) product.get("price")).doubleValue();

                OrderItem oi = new OrderItem();
                oi.setOrder(order);
                oi.setProductId(item.getProductId());
                oi.setQuantity(item.getQuantity());
                oi.setPriceAtPurchase(price);

                order.getItems().add(oi);
                total += price * item.getQuantity();
            }

            order.setTotalAmount(total);
            return orderRepository.save(order);

        } catch (Exception ex) {

            for (OrderCreateRequest.Item item : processed) {
                productClient.restoreStock(
                        item.getProductId(),
                        Collections.singletonMap("quantity", item.getQuantity())

                );
            }
            throw ex;
        }
    }
    @Transactional
    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }
    @Transactional
    public OrderSummaryResponse summary(Long id) {
        Order order = getOrder(id);

        double totalAmount = order.getItems()
                .stream()
                .mapToDouble(i -> i.getPriceAtPurchase() * i.getQuantity())
                .sum();

        int totalItems = order.getItems()
                .stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();

        Map<Long, Integer> qtyByProduct = order.getItems()
                .stream()
                .collect(Collectors.groupingBy(
                        OrderItem::getProductId,
                        Collectors.summingInt(OrderItem::getQuantity)
                ));

        OrderSummaryResponse resp = new OrderSummaryResponse();
        resp.setOrderId(order.getId());
        resp.setTotalAmount(totalAmount);
        resp.setProductWiseQuantity(qtyByProduct);
        return resp;
    }
}
