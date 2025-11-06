package com.demo.guava.collectionsdemo;

import com.demo.guava.collectionsdemo.model.*;
import com.demo.guava.collectionsdemo.repository.*;
import com.demo.guava.collectionsdemo.service.*;
import com.demo.guava.collectionsdemo.util.GuavaCollectionUtils;
import com.demo.guava.collectionsdemo.util.PagedDbBackedList;
import com.google.common.collect.*;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class GuavaCollectionsDemoApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    // ========== ImmutableList Tests ==========

    @Test
    void testImmutableList() {
        ImmutableList<String> list = ImmutableList.of("A", "B", "C");

        assertEquals(3, list.size());
        assertTrue(list.contains("A"));

        // Test immutability
        assertThrows(UnsupportedOperationException.class, () -> {
            list.add("D");
        });
    }

    @Test
    void testImmutableListBuilder() {
        ImmutableList<Integer> list = ImmutableList.<Integer>builder()
                .add(1)
                .add(2, 3)
                .addAll(Arrays.asList(4, 5))
                .build();

        assertEquals(5, list.size());
        assertEquals(ImmutableList.of(1, 2, 3, 4, 5), list);
    }

    // ========== ImmutableSet Tests ==========

    @Test
    void testImmutableSet() {
        ImmutableSet<String> set = ImmutableSet.of("apple", "banana", "apple");

        assertEquals(2, set.size()); // Duplicates removed
        assertTrue(set.contains("apple"));
    }

    // ========== ImmutableMap Tests ==========

    @Test
    void testImmutableMap() {
        ImmutableMap<String, Integer> map = ImmutableMap.of(
                "one", 1,
                "two", 2,
                "three", 3
        );

        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(2), map.get("two"));
    }

    @Test
    void testImmutableMapBuilder() {
        ImmutableMap<String, String> map = ImmutableMap.<String, String>builder()
                .put("A", "Apple")
                .put("B", "Banana")
                .putAll(Map.of("C", "Cherry", "D", "Date"))
                .build();

        assertEquals(4, map.size());
    }

    // ========== Multiset Tests ==========

    @Test
    void testMultiset() {
        Multiset<String> multiset = HashMultiset.create();

        multiset.add("apple");
        multiset.add("banana");
        multiset.add("apple");
        multiset.add("apple", 3);

        assertEquals(5, multiset.count("apple"));
        assertEquals(1, multiset.count("banana"));
        assertEquals(2, multiset.elementSet().size());
    }

    @Test
    void testRoleDistribution() {
        ImmutableMultiset<String> distribution = userService.getRoleDistribution();

        assertNotNull(distribution);
        assertTrue(distribution.count("USER") > 0);
        System.out.println("Role Distribution: " + distribution);
    }

    // ========== Multimap Tests ==========

    @Test
    void testMultimap() {
        Multimap<String, String> multimap = HashMultimap.create();

        multimap.put("user1", "ADMIN");
        multimap.put("user1", "USER");
        multimap.put("user2", "USER");

        assertEquals(2, multimap.get("user1").size());
        assertEquals(1, multimap.get("user2").size());
        assertTrue(multimap.containsEntry("user1", "ADMIN"));
    }

    @Test
    void testUsersByRole() {
        Multimap<String, User> roleMap = userService.getUsersByRole();

        assertNotNull(roleMap);
        assertTrue(roleMap.containsKey("USER"));
        System.out.println("Users by Role: " + roleMap.asMap());
    }

    @Test
    void testProductsByCategory() {
        Multimap<String, Product> categoryMap = productService.getProductsByCategory();

        assertNotNull(categoryMap);
        assertTrue(categoryMap.containsKey("Electronics"));
        System.out.println("Products by Category: " + categoryMap.keySet());
    }

    // ========== BiMap Tests ==========

    @Test
    void testBiMap() {
        BiMap<String, Integer> biMap = HashBiMap.create();

        biMap.put("Alice", 1);
        biMap.put("Bob", 2);

        assertEquals(Integer.valueOf(1), biMap.get("Alice"));
        assertEquals("Alice", biMap.inverse().get(1));

        // Test uniqueness
        assertThrows(IllegalArgumentException.class, () -> {
            biMap.put("Charlie", 1); // Value 1 already exists
        });

        // Force put
        biMap.forcePut("Charlie", 1);
        assertNull(biMap.get("Alice")); // Alice is removed
    }

    @Test
    void testUsernameEmailMap() {
        BiMap<String, String> biMap = userService.getUsernameEmailMap();

        assertNotNull(biMap);
        assertTrue(biMap.size() > 0);

        // Can look up in both directions
        String email = biMap.get("john_doe");
        String username = biMap.inverse().get(email);

        assertEquals("john_doe", username);
        System.out.println("Username-Email BiMap: " + biMap);
    }

    // ========== Table Tests ==========

    @Test
    void testTable() {
        Table<String, String, Integer> table = HashBasedTable.create();

        table.put("User1", "Product1", 5);
        table.put("User1", "Product2", 3);
        table.put("User2", "Product1", 2);

        assertEquals(Integer.valueOf(5), table.get("User1", "Product1"));
        assertEquals(2, table.row("User1").size());
        assertEquals(2, table.column("Product1").size());
    }

    @Test
    void testOrderSummaryTable() {
        Table<Long, Long, Integer> table = orderService.createOrderSummaryTable();

        assertNotNull(table);
        System.out.println("Order Summary Table:");
        System.out.println("Rows: " + table.rowKeySet());
        System.out.println("Columns: " + table.columnKeySet());

        for (Table.Cell<Long, Long, Integer> cell : table.cellSet()) {
            System.out.printf("User %d bought %d of Product %d%n",
                    cell.getRowKey(), cell.getValue(), cell.getColumnKey());
        }
    }

    // ========== RangeMap Tests ==========

    @Test
    void testRangeMap() {
        RangeMap<Integer, String> rangeMap = TreeRangeMap.create();

        rangeMap.put(Range.closedOpen(0, 18), "Minor");
        rangeMap.put(Range.closedOpen(18, 65), "Adult");
        rangeMap.put(Range.atLeast(65), "Senior");

        assertEquals("Minor", rangeMap.get(10));
        assertEquals("Adult", rangeMap.get(30));
        assertEquals("Senior", rangeMap.get(70));
    }

    @Test
    void testPriceCategories() {
        RangeMap<BigDecimal, String> priceRanges = productService.getPriceCategories();

        assertEquals("Budget", priceRanges.get(new BigDecimal("15")));
        assertEquals("Mid-Range", priceRanges.get(new BigDecimal("50")));
        assertEquals("Premium", priceRanges.get(new BigDecimal("500")));
    }

    // ========== RangeSet Tests ==========

    @Test
    void testRangeSet() {
        RangeSet<Integer> rangeSet = TreeRangeSet.create();

        rangeSet.add(Range.closed(1, 10));
        rangeSet.add(Range.closed(15, 20));
        rangeSet.add(Range.closed(8, 12)); // Overlaps and merges

        assertTrue(rangeSet.contains(5));
        assertTrue(rangeSet.contains(11));
        assertFalse(rangeSet.contains(13));

        System.out.println("Ranges: " + rangeSet.asRanges());
    }

    // ========== PagedDbBackedList Tests ==========

    @Test
    void testPagedDbBackedList() {
        PagedDbBackedList<User> pagedUsers = new PagedDbBackedList<>(
                userRepository::findActiveUsersPaged,
                2 // Small page size for testing
        );

        int count = 0;
        for (User user : pagedUsers) {
            assertNotNull(user);
            count++;
            System.out.println("Loaded user: " + user.getUsername());
        }

        assertTrue(count > 0);
        System.out.println("Total users loaded: " + count);
    }

    @Test
    void testPagedProducts() {
        Iterable<Product> pagedProducts = productService.getAvailableProductsLazy();

        int count = 0;
        for (Product product : pagedProducts) {
            assertNotNull(product);
            count++;
        }

        assertTrue(count > 0);
        System.out.println("Total products loaded: " + count);
    }

    // ========== JSON Serialization Tests ==========

    @Test
    void testJacksonSerialization() {
        ImmutableList<String> list = ImmutableList.of("A", "B", "C");

        String json = GuavaCollectionUtils.toJsonJackson(list);
        assertNotNull(json);
        assertTrue(json.contains("\"A\""));

        System.out.println("Jackson JSON: " + json);
    }

    @Test
    void testGsonSerialization() {
        ImmutableMap<String, Integer> map = ImmutableMap.of(
                "one", 1,
                "two", 2
        );

        String json = GuavaCollectionUtils.toJsonGson(map);
        assertNotNull(json);
        assertTrue(json.contains("\"one\""));

        System.out.println("Gson JSON: " + json);

        // Deserialize
        Map<String, Integer> deserialized = GuavaCollectionUtils.fromJsonGson(
                json,
                new TypeToken<Map<String, Integer>>(){}.getType()
        );

        assertEquals(2, deserialized.size());
    }

    @Test
    void testComplexObjectSerialization() {
        BiMap<String, String> biMap = userService.getUsernameEmailMap();

        // Serialize with Jackson
        String jacksonJson = GuavaCollectionUtils.toJsonJackson(biMap);
        System.out.println("BiMap as JSON (Jackson): " + jacksonJson);

        // Serialize with Gson
        String gsonJson = GuavaCollectionUtils.toJsonGson(biMap);
        System.out.println("BiMap as JSON (Gson): " + gsonJson);
    }

    // ========== Analytics Tests ==========

    @Test
    void testTopProducts() {
        List<Map.Entry<String, Integer>> topProducts =
                analyticsService.getTopProducts(5);

        assertNotNull(topProducts);
        System.out.println("Top Products:");
        topProducts.forEach(entry ->
                System.out.println(entry.getKey() + ": " + entry.getValue())
        );
    }

    @Test
    void testRevenueByCategory() {
        ImmutableMap<String, BigDecimal> revenue =
                analyticsService.getRevenueByCategory();

        assertNotNull(revenue);
        System.out.println("Revenue by Category:");
        revenue.forEach((category, amount) ->
                System.out.println(category + ": $" + amount)
        );
    }

    @Test
    void testFrequentlyBoughtTogether() {
        Multimap<String, String> associations =
                analyticsService.getFrequentlyBoughtTogether();

        assertNotNull(associations);
        System.out.println("Frequently Bought Together:");
        associations.asMap().forEach((product, related) ->
                System.out.println(product + " -> " + related)
        );
    }

    // ========== Collection Utilities Tests ==========

    @Test
    void testCollectionTransformations() {
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", "value2");

        ImmutableMap<String, String> immutableMap =
                GuavaCollectionUtils.toImmutableMap(map);

        assertEquals(2, immutableMap.size());
        assertThrows(UnsupportedOperationException.class, () -> {
            immutableMap.put("key3", "value3");
        });
    }

    @Test
    void testListPartitioning() {
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        List<List<Integer>> partitions = Lists.partition(numbers, 3);

        assertEquals(4, partitions.size());
        assertEquals(3, partitions.get(0).size());
        assertEquals(1, partitions.get(3).size());

        System.out.println("Partitions: " + partitions);
    }

    @Test
    void testSetOperations() {
        Set<String> set1 = Sets.newHashSet("A", "B", "C");
        Set<String> set2 = Sets.newHashSet("B", "C", "D");

        // Union
        Set<String> union = Sets.union(set1, set2);
        assertEquals(4, union.size());

        // Intersection
        Set<String> intersection = Sets.intersection(set1, set2);
        assertEquals(2, intersection.size());

        // Difference
        Set<String> difference = Sets.difference(set1, set2);
        assertEquals(1, difference.size());
        assertTrue(difference.contains("A"));

        System.out.println("Union: " + union);
        System.out.println("Intersection: " + intersection);
        System.out.println("Difference: " + difference);
    }
}
