package com.ecom.orderservice;

import com.ecom.orderservice.controller.OrderController;
import com.ecom.orderservice.dto.OrderCreateRequest;
import com.ecom.orderservice.dto.OrderSummaryResponse;
import com.ecom.orderservice.entity.Order;
import com.ecom.orderservice.exception.GlobalExceptionHandler;
import com.ecom.orderservice.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
        import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class) // include only if you created it
class OrderControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private OrderService orderService;

    @Test
    void place_shouldReturnOk_andCallService() throws Exception {
        // request body
        OrderCreateRequest req = new OrderCreateRequest();
        req.setItems(Arrays.asList(item(1L, 2), item(2L, 1)));

        // service return
        Order saved = new Order();
        saved.setId(10L);
        saved.setCustomerEmail("a@test.com");
        saved.setStatus("CONFIRMED");
        saved.setTotalAmount(250.0);

        when(orderService.placeOrder(eq("a@test.com"), any(OrderCreateRequest.class)))
                .thenReturn(saved);

        mockMvc.perform(post("/orders")
                        .header("X-Customer-Email", "a@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(10)))
                .andExpect(jsonPath("$.customerEmail", is("a@test.com")))
                .andExpect(jsonPath("$.status", is("CONFIRMED")))
                .andExpect(jsonPath("$.totalAmount", is(250.0)));

        verify(orderService, times(1)).placeOrder(eq("a@test.com"), any(OrderCreateRequest.class));
    }

    @Test
    void get_shouldReturnOk() throws Exception {
        Order order = new Order();
        order.setId(5L);
        order.setCustomerEmail("a@test.com");
        order.setStatus("CONFIRMED");
        order.setTotalAmount(100.0);

        when(orderService.getOrder(5L)).thenReturn(order);

        mockMvc.perform(get("/orders/5"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(5)))
                .andExpect(jsonPath("$.customerEmail", is("a@test.com")))
                .andExpect(jsonPath("$.status", is("CONFIRMED")))
                .andExpect(jsonPath("$.totalAmount", is(100.0)));

        verify(orderService, times(1)).getOrder(5L);
    }

//    @Test
//    void summary_shouldReturnOk() throws Exception {
//        OrderSummaryResponse resp = new OrderSummaryResponse();
//        resp.setOrderId(7L);
//        resp.setTotalAmount(550.0);
//
//        Map<Long, Integer> pwq = new HashMap<>();
//        pwq.put(101L, 5);
//        pwq.put(102L, 1);
//        resp.setProductWiseQuantity(pwq);
//
//        when(orderService.summary(7L)).thenReturn(resp);
//
//        mockMvc.perform(get("/orders/7/summary"))
//                .andExpect(status().isOk())
//                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
//                .andExpect(jsonPath("$.orderId", is(7)))
//                .andExpect(jsonPath("$.totalAmount", is(550.0)))
//                // Map<Long,Integer> becomes JSON object keys as strings
//                .andExpect(jsonPath("$.productWiseQuantity", is(5)))
//                .andExpect(jsonPath("$.productWiseQuantity", is(1)));
//
//        verify(orderService, times(1)).summary(7L);
//    }
//
//    @Test
//    void get_shouldReturn404_whenOrderNotFound() throws Exception {
//        when(orderService.getOrder(99L))
//                .thenThrow(new RuntimeException("Order not found: 99"));
//
//        mockMvc.perform(get("/orders/99"))
//                .andExpect(status().isNotFound())
//                .andExpect(jsonPath("$.status", is(404)))
//                .andExpect(jsonPath("$.message", is("Order not found: 99")));
//
//        verify(orderService, times(1)).getOrder(99L);
//    }

    // helper to build request items
    private static OrderCreateRequest.Item item(Long productId, int qty) {
        OrderCreateRequest.Item i = new OrderCreateRequest.Item();
        i.setProductId(productId);
        i.setQuantity(qty);
        return i;
    }
}
