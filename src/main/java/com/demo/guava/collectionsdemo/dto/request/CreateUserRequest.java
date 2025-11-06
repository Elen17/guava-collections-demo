package com.demo.guava.collectionsdemo.dto.request;

import com.google.common.collect.ImmutableSet;
import lombok.Data;

import java.util.Set;

@Data
public class CreateUserRequest {
    private String username;
    private String email;
    private Set<String> roles;

    public ImmutableSet<String> getRoles() {
        return roles != null ? ImmutableSet.copyOf(roles) : ImmutableSet.of();
    }
}
