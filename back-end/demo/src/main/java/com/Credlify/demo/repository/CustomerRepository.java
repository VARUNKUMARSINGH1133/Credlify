package com.Credlify.demo.repository;

import com.Credlify.demo.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByBusinessProfile_Id(Long businessId);
    List<Customer> findByBusinessProfile_Owner_Id(Long ownerId);
    Optional<Customer> findByEmail(String email);
}
