package com.banking.service;

import com.banking.exception.*;
import com.banking.model.User;
import com.banking.repository.UserRepository;
import com.banking.thread.AuditLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final AuditLogger auditLogger;

    /** Register a new user */
    @Transactional
    public User register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + user.getEmail());
        }
        User saved = userRepository.save(user);
        // Fire-and-forget audit log on background thread
        auditLogger.log("USER_REGISTERED", "New user registered: " + saved.getEmail());
        log.info("User registered: {}", saved.getEmail());
        return saved;
    }

    /** Simple credential login */
    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException("No account found with email: " + email));
        if (!user.getPassword().equals(password)) {
            auditLogger.log("LOGIN_FAILED", "Failed login for: " + email);
            throw new AuthenticationException("Invalid password.");
        }
        auditLogger.log("LOGIN_SUCCESS", "User logged in: " + email);
        return user;
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    @Transactional
    public void delete(Long id) {
        User user = getById(id);
        userRepository.delete(user);
        auditLogger.log("USER_DELETED", "User deleted: " + user.getEmail());
    }
}
