package com.demo.guava.collectionsdemo.service;

import com.demo.guava.collectionsdemo.model.*;
import com.demo.guava.collectionsdemo.repository.*;
import com.google.common.collect.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    /**
     * Get top N products by sales using Multiset
     */
    @Transactional(readOnly = true)
    public List<Map.Entry<String, Integer>> getTopProducts(int topN) {
        Multiset<String> productSales = HashMultiset.create();

        for (Order order : orderRepository.findAll()) {
            for (OrderItem item : order.getItems()) {
                productSales.add(
                        item.getProduct().getName(),
                        item.getQuantity()
                );
            }
        }

        return Multisets.copyHighestCountFirst(productSales)
                .entrySet()
                .stream()
                .limit(topN)
                .map(entry -> Map.entry(entry.getElement(), entry.getCount()))
                .collect(Collectors.toList());
    }

    /**
     * Calculate revenue by category
     */
    @Transactional(readOnly = true)
    public ImmutableMap<String, BigDecimal> getRevenueByCategory() {
        Map<String, BigDecimal> revenue = new HashMap<>();

        for (Order order : orderRepository.findAll()) {
            for (OrderItem item : order.getItems()) {
                String category = item.getProduct().getCategory();
                BigDecimal itemRevenue = item.getPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));

                revenue.merge(category, itemRevenue, BigDecimal::add);
            }
        }

        return ImmutableMap.copyOf(revenue);
    }

    /**
     * Get products that are frequently bought together
     */
    @Transactional(readOnly = true)
    public Multimap<String, String> getFrequentlyBoughtTogether() {
        Multimap<String, String> associations = HashMultimap.create();

        for (Order order : orderRepository.findAll()) {
            List<String> productNames = order.getItems().stream()
                    .map(item -> item.getProduct().getName())
                    .collect(Collectors.toList());

            // Create pairs
            for (int i = 0; i < productNames.size(); i++) {
                for (int j = i + 1; j < productNames.size(); j++) {
                    associations.put(productNames.get(i), productNames.get(j));
                    associations.put(productNames.get(j), productNames.get(i));
                }
            }
        }

        return ImmutableMultimap.copyOf(associations);
    }
}
