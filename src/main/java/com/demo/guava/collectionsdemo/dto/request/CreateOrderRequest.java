package com.demo.guava.collectionsdemo.dto.request;

import com.google.common.collect.ImmutableMap;
import lombok.Data;

import java.util.Map;

@Data
public class CreateOrderRequest {
    private Long userId;
    private Map<Long, Integer> productQuantities;

    public Map<Long, Integer> getProductQuantities() {
        return productQuantities != null ? ImmutableMap.copyOf(productQuantities) : ImmutableMap.of();
    }
}
