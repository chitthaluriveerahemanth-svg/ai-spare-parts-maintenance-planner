package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.User;
import com.smartfactory.planner.entity.Enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    List<User> findByRole(Role role);
    boolean existsByUsername(String username);
}
