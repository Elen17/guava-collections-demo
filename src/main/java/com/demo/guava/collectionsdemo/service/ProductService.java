package com.demo.guava.collectionsdemo.service;

import com.demo.guava.collectionsdemo.model.Product;
import com.demo.guava.collectionsdemo.repository.ProductRepository;
import com.demo.guava.collectionsdemo.util.PagedDbBackedList;
import com.google.common.collect.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Get products indexed by category using Multimap
     */
    @Transactional(readOnly = true)
    public Multimap<String, Product> getProductsByCategory() {
        return Multimaps.index(
                productRepository.findAll(),
                Product::getCategory
        );
    }

    /**
     * Create tag index for fast search
     */
    @Transactional(readOnly = true)
    public Multimap<String, Product> createTagIndex() {
        Multimap<String, Product> tagIndex = HashMultimap.create();

        for (Product product : productRepository.findAll()) {
            for (String tag : product.getTags()) {
                tagIndex.put(tag.toLowerCase(), product);
            }
        }

        return ImmutableMultimap.copyOf(tagIndex);
    }

    /**
     * Get price ranges using RangeMap
     */
    public RangeMap<BigDecimal, String> getPriceCategories() {
        RangeMap<BigDecimal, String> priceRanges = TreeRangeMap.create();

        priceRanges.put(Range.lessThan(new BigDecimal("20")), "Budget");
        priceRanges.put(
                Range.closedOpen(new BigDecimal("20"), new BigDecimal("100")),
                "Mid-Range"
        );
        priceRanges.put(Range.atLeast(new BigDecimal("100")), "Premium");

        return priceRanges;
    }

    /**
     * Get available products as paged iterable
     */
    public Iterable<Product> getAvailableProductsLazy() {
        return new PagedDbBackedList<>(
                productRepository::findAvailableProductsPaged,
                50
        );
    }

    /**
     * Create product with tags
     */
    @Transactional
    public Product createProduct(String name, String description,
                                 BigDecimal price, String category,
                                 Collection<String> tags, Integer stock) {
        Product product = Product.builder()
                .name(name)
                .description(description)
                .price(price)
                .category(category)
                .tags(Lists.newArrayList(tags))
                .stockQuantity(stock)
                .build();

        return productRepository.save(product);
    }
}
