package com.demo.guava.collectionsdemo.controller;

import com.demo.guava.collectionsdemo.dto.request.CreateOrderRequest;
import com.demo.guava.collectionsdemo.model.Order;
import com.demo.guava.collectionsdemo.model.OrderStatus;
import com.demo.guava.collectionsdemo.service.AnalyticsService;
import com.demo.guava.collectionsdemo.service.OrderService;
import com.google.common.collect.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AnalyticsService analyticsService;

    @GetMapping("/by-user")
    public ResponseEntity<Map<Long, Collection<Order>>> getOrdersByUser() {
        Multimap<Long, Order> multimap = orderService.getOrdersByUser();
        return ResponseEntity.ok(multimap.asMap());
    }

    @GetMapping("/status-distribution")
    public ResponseEntity<Map<OrderStatus, Integer>> getStatusDistribution() {
        ImmutableMultiset<OrderStatus> distribution =
                orderService.getOrderStatusDistribution();

        Map<OrderStatus, Integer> result = distribution.entrySet().stream()
                .collect(ImmutableMap.toImmutableMap(
                        Multiset.Entry::getElement,
                        Multiset.Entry::getCount
                ));

        return ResponseEntity.ok(result);
    }

    @GetMapping("/summary-table")
    public ResponseEntity<Map<Long, Map<Long, Integer>>> getOrderSummary() {
        Table<Long, Long, Integer> table = orderService.createOrderSummaryTable();
        return ResponseEntity.ok(table.rowMap());
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest request) {
        Order order = orderService.createOrder(
                request.getUserId(),
                request.getProductQuantities()
        );
        return ResponseEntity.ok(order);
    }

    @GetMapping("/analytics/top-products")
    public ResponseEntity<List<Map.Entry<String, Integer>>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(analyticsService.getTopProducts(limit));
    }

    @GetMapping("/analytics/revenue-by-category")
    public ResponseEntity<Map<String, BigDecimal>> getRevenueByCategory() {
        return ResponseEntity.ok(analyticsService.getRevenueByCategory());
    }

    @GetMapping("/analytics/bought-together")
    public ResponseEntity<Map<String, Collection<String>>> getBoughtTogether() {
        Multimap<String, String> associations =
                analyticsService.getFrequentlyBoughtTogether();
        return ResponseEntity.ok(associations.asMap());
    }
}

