package com.Credlify.demo.controller;


import com.Credlify.demo.config.UserPrincipal;
import com.Credlify.demo.dto.CustomerDTO;
import com.Credlify.demo.model.Customer;
import com.Credlify.demo.model.Role;
import com.Credlify.demo.model.Users;
import com.Credlify.demo.repository.CustomerRepository;
import com.Credlify.demo.repository.UsersRepository;
import com.Credlify.demo.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
public class CustomerController {
    private final CustomerService customerService;
    private final UsersRepository usersRepository;
    private final CustomerRepository customerRepository;

    @PreAuthorize("hasAnyRole('OWNER','STAFF')")
    @PostMapping("/createcustomer")
    public ResponseEntity<Customer> createCustomer(@RequestBody CustomerDTO dto, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Long userId = userPrincipal.getId(); // or getUsername(), depending on your implementation

        Users owner = usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(customerService.createCustomer(dto, owner));
    }

    @PreAuthorize("hasAnyRole('OWNER','STAFF')")
    @GetMapping("/allcustomer")
    public ResponseEntity<List<Customer>> getCustomers(Authentication authentication) {
        Long ownerId = ((UserPrincipal) authentication.getPrincipal()).getId();
        Users owner = usersRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found"));
        List<Customer> customers = customerService.getCustomersForOwner(owner);
        return ResponseEntity.ok(customers);
    }

    @PreAuthorize("hasAnyRole('OWNER','STAFF')")
    @GetMapping("/customer/{id}")
    public ResponseEntity<Customer> getCustomer(@PathVariable Long id, Authentication authentication) {
        Long ownerId = ((UserPrincipal) authentication.getPrincipal()).getId();
        Users owner = usersRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found"));
        Customer customer = customerService.getCustomerByIdForOwner(id, owner);
        return ResponseEntity.ok(customer);
    }

    @PreAuthorize("hasAnyRole('OWNER','STAFF')")
    @PutMapping("/update-customer/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody CustomerDTO dto, Authentication authentication) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        Long userId = principal.getId();
        String role = String.valueOf(principal.getRole());

        Users user = usersRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Enforce business profile match for both OWNER and STAFF
        if (user.getBusinessProfiles() == null || customer.getBusinessProfile() == null ||
                !user.getBusinessProfiles().stream()
                        .noneMatch(bp -> bp.getId().equals(customer.getBusinessProfile().getId())))  {
            throw new RuntimeException("You can only update customers in your own business profile.");
        }

        Customer updatedCustomer = customerService.updateCustomer(id, dto, user);

        return ResponseEntity.ok(updatedCustomer);
    }

    @PreAuthorize("hasRole('OWNER')")
    @DeleteMapping("/delete-customer/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id, Authentication authentication) {
        Long ownerId = ((UserPrincipal) authentication.getPrincipal()).getId();
        Users owner = usersRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found"));
        customerService.deleteCustomer(id, owner);
        return ResponseEntity.noContent().build();
    }
}
