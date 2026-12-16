package com.inventory.service;

import com.inventory.entity.User;

import java.util.Optional;

/**
 * Abstraction for authentication operations.
 */
public interface AuthOperations {

    Optional<User> authenticate(String username, String password);
}
