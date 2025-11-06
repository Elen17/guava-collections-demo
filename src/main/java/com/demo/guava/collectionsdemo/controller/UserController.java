package com.demo.guava.collectionsdemo.controller;

import com.demo.guava.collectionsdemo.dto.request.CreateUserRequest;
import com.demo.guava.collectionsdemo.model.User;
import com.demo.guava.collectionsdemo.service.UserService;
import com.google.common.collect.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{username}")
    public ResponseEntity<User> getUser(@PathVariable String username) {
        return ResponseEntity.ok(userService.getUserByUsername(username));
    }

    @GetMapping("/by-role")
    public ResponseEntity<Map<String, Collection<User>>> getUsersByRole() {
        Multimap<String, User> multimap = userService.getUsersByRole();
        return ResponseEntity.ok(multimap.asMap());
    }

    @GetMapping("/username-email-map")
    public ResponseEntity<BiMap<String, String>> getUsernameEmailMap() {
        return ResponseEntity.ok(userService.getUsernameEmailMap());
    }

    @GetMapping("/role-distribution")
    public ResponseEntity<Map<String, Integer>> getRoleDistribution() {
        ImmutableMultiset<String> distribution = userService.getRoleDistribution();

        Map<String, Integer> result = distribution.entrySet().stream()
                .collect(ImmutableMap.toImmutableMap(
                        Multiset.Entry::getElement,
                        Multiset.Entry::getCount
                ));

        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody CreateUserRequest request) {
        User user = userService.createUser(
                request.getUsername(),
                request.getEmail(),
                request.getRoles()
        );
        return ResponseEntity.ok(user);
    }
}
