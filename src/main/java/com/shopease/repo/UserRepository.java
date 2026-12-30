
package com.shopease.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shopease.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmail(String email);
}

