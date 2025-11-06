package com.demo.guava.collectionsdemo.service;

import com.demo.guava.collectionsdemo.model.*;
import com.demo.guava.collectionsdemo.repository.OrderRepository;
import com.demo.guava.collectionsdemo.repository.ProductRepository;
import com.demo.guava.collectionsdemo.repository.UserRepository;
import com.demo.guava.collectionsdemo.util.PagedDbBackedList;
import com.google.common.collect.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private static final int DEFAULT_PAGE_SIZE = 20;

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    /**
     * Get orders grouped by user
     * Used Multimap as a response, as one user can have Multiple orders;
     * instead of a Map<Long, Collection<Order>> or Map<Long, List<Order>>
     * method `index` returns ImmutableListMultimap
     */
    @Transactional(readOnly = true)
    public Multimap<Long, Order> getOrdersByUser() {
        log.info("Getting all orders grouped by user");
        return Multimaps.index(
                orderRepository.findAll(),
                order -> order.getUser().getId()
        );
    }

    /**
     * Count orders by status
     * Using Multiset as a response, as there can be multiple orders with same status
     * And instead of Map<OrderStatus, Integer> using Multiset inner counter
     */
    @Transactional(readOnly = true)
    public ImmutableMultiset<OrderStatus> getOrderStatusDistribution() {
        log.info("Counting count of orders per order status");
        // creating an empty Multiset through EnumMultiset
        Multiset<OrderStatus> statusCounts = EnumMultiset.create(OrderStatus.class);

        for (Order order : orderRepository.findAll()) {
            // adding order's status to the Multiset
            // it will increment the counter if the status is already present
            statusCounts.add(order.getStatus());
        }

        return ImmutableMultiset.copyOf(statusCounts);
    }

    /**
     * Create order summary table (User x Product -> Quantity)
     * Returns ImmutableTable as a mapping table between users and products
     * to get the quantity of a product bought by a user; full order history
     * Instead of Map<Long, Map<Long, Integer>>
     */
    @Transactional(readOnly = true)
    public Table<Long, Long, Integer> createOrderSummaryTable() {
        log.info("Getting order summary table (User x Product -> Quantity)");
        Table<Long, Long, Integer> summary = HashBasedTable.create();

        for (Order order : orderRepository.findAll()) {
            Long userId = order.getUser().getId();
            for (OrderItem item : order.getItems()) {
                Long productId = item.getProduct().getId();
                summary.put(
                        userId,
                        productId,
                        Objects.requireNonNullElse(summary.get(userId, productId), 0) + item.getQuantity()
                );
            }
        }

        return ImmutableTable.copyOf(summary);
    }

    /**
     * Get user orders as paged iterable
     */
    public Iterable<Order> getUserOrdersLazy(Long userId, Integer pageSize) {
        return new PagedDbBackedList<>(
                pageable -> orderRepository.findByUserIdPaged(userId, pageable),
                ObjectUtils.defaultIfNull(pageSize, DEFAULT_PAGE_SIZE)
        );
    }

    /**
     * Create order
     */
    @Transactional
    public Order createOrder(Long userId, Map<Long, Integer> productQuantities) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(entry.getValue())
                    .price(product.getPrice())
                    .build();

            order.getItems().add(item);
            total = total.add(product.getPrice().multiply(
                    BigDecimal.valueOf(entry.getValue())
            ));
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }
}
