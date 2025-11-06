package com.demo.guava.collectionsdemo.service;

import com.demo.guava.collectionsdemo.model.User;
import com.demo.guava.collectionsdemo.repository.UserRepository;
import com.demo.guava.collectionsdemo.util.PagedDbBackedList;
import com.google.common.collect.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    /**
     * Get user by username (with caching via ImmutableMap in real scenario)
     */
    @Transactional(readOnly = true)
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    /**
     * Get users grouped by roles using Multimap
     */
    @Transactional(readOnly = true)
    public Multimap<String, User> getUsersByRole() {
        Multimap<String, User> roleUserMap = HashMultimap.create();

        for (User user : userRepository.findByActiveTrue()) {
            for (String role : user.getRoles()) {
                roleUserMap.put(role, user);
            }
        }

        return ImmutableMultimap.copyOf(roleUserMap);
    }

    /**
     * Get users with BiMap for bidirectional username-email lookup
     */
    @Transactional(readOnly = true)
    public BiMap<String, String> getUsernameEmailMap() {
        BiMap<String, String> biMap = HashBiMap.create();

        for (User user : userRepository.findAll()) {
            biMap.put(user.getUsername(), user.getEmail());
        }

        return ImmutableBiMap.copyOf(biMap);
    }

    /**
     * Count users per role using Multiset
     */
    @Transactional(readOnly = true)
    public ImmutableMultiset<String> getRoleDistribution() {
        Multiset<String> roleCounts = HashMultiset.create();

        for (User user : userRepository.findAll()) {
            roleCounts.addAll(user.getRoles());
        }

        return ImmutableMultiset.copyOf(roleCounts);
    }

    /**
     * Get all active users as paged iterable (memory efficient)
     */
    public Iterable<User> getAllActiveUsersLazy() {
        return new PagedDbBackedList<>(
                userRepository::findActiveUsersPaged,
                100  // Page size
        );
    }

    /**
     * Create user with roles
     */
    @Transactional
    public User createUser(String username, String email, Collection<String> roles) {
        User user = User.builder()
                .username(username)
                .email(email)
                .roles(Sets.newHashSet(roles))
                .active(true)
                .build();

        return userRepository.save(user);
    }
}

