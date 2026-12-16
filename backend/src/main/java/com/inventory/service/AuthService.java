package com.inventory.service;

import com.inventory.config.PasswordUtil;
import com.inventory.entity.User;
import com.inventory.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service handling admin authentication against the MySQL {@code users} table.
 */
@Service
@Transactional(readOnly = true)
public class AuthService implements AuthOperations {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByUsernameIgnoreCase(username.trim())
                .filter(User::isActive)
                .filter(user -> PasswordUtil.matches(password, user.getPasswordHash()));
    }
}
