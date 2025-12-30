package com.banco.prestamos.domain.port.out;

import com.banco.prestamos.domain.model.User;

import java.util.Optional;

/**
 * Puerto de salida para operaciones de persistencia de Usuario
 */
public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}

