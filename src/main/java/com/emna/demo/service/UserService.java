package com.emna.demo.service;

import java.util.List;
import java.util.Optional;

import com.emna.demo.model.User;

public interface UserService {

    // CRUD
    User saveUser(User user);

    User updateUser(User user);

    void deleteUser(User user);

    void deleteUserById(Long id);

    User getUser(Long id);

    List<User> getAllUsers();

    // Pour Spring Security
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String identifier);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}