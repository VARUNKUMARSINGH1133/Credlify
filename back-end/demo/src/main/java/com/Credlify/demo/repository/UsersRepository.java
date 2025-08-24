package com.Credlify.demo.repository;

import com.Credlify.demo.model.Role;
import com.Credlify.demo.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users,Long> {
    Users findByUsername(String username);
    boolean existsByRole(Role role);
    Users findByEmail(String email);
    Users findByIdAndRole(Long id, Role role);
    long countByRole(Role role);
}

