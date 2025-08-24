package com.Credlify.demo.service;

import com.Credlify.demo.dto.CustomerDTO;
import com.Credlify.demo.model.BusinessProfile;
import com.Credlify.demo.model.Customer;
import com.Credlify.demo.model.Users;
import com.Credlify.demo.repository.BusinessProfileRepository;
import com.Credlify.demo.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final BusinessProfileRepository businessProfileRepository;
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public Customer createCustomer(CustomerDTO dto, Users owner) {
        logger.info("Attempting to create customer for businessId={} by ownerId={}", dto.getBusinessId(), owner.getId());
        BusinessProfile business = businessProfileRepository.findById(dto.getBusinessId())
                .orElseThrow(() -> {
                    logger.error("Business not found for id={}", dto.getBusinessId());
                    return new RuntimeException("Business not found");
                });

        if (!business.getOwner().getId().equals(owner.getId())) {
            logger.warn("Unauthorized customer creation attempt by userId={} for businessId={}", owner.getId(), dto.getBusinessId());
            throw new RuntimeException("Not authorized");
        }

        String hashPassword = encoder.encode(dto.getPassword());
        Customer customer = new Customer();
        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        customer.setPassword(hashPassword);
        customer.setPhone(dto.getPhone());
        customer.setRelationshipType(dto.getRelationshipType());
        customer.setNotes(dto.getNotes());
        customer.setBusinessProfile(business);

        Customer savedCustomer = customerRepository.save(customer);
        logger.info("Customer created with id={} for businessId={}", savedCustomer.getId(), dto.getBusinessId());
        return savedCustomer;
    }

    public List<Customer> getCustomersForOwner(Users owner) {
        logger.info("Retrieving customers for ownerId={}", owner.getId());
        return customerRepository.findByBusinessProfile_Owner_Id(owner.getId());
    }

    public Customer getCustomerByIdForOwner(Long customerId, Users owner) {
        logger.info("Retrieving customerId={} for ownerId={}", customerId, owner.getId());
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    logger.error("Customer not found for id={}", customerId);
                    return new RuntimeException("Customer not found");
                });

        if (!customer.getBusinessProfile().getOwner().getId().equals(owner.getId())) {
            logger.warn("Unauthorized access attempt to customerId={} by userId={}", customerId, owner.getId());
            throw new RuntimeException("Not authorized");
        }

        return customer;
    }

    public Customer updateCustomer(Long customerId, CustomerDTO dto, Users owner) {
        logger.info("Attempting to update customerId={} by ownerId={}", customerId, owner.getId());
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    logger.error("Customer not found for id={}", customerId);
                    return new RuntimeException("Customer not found");
                });

        if (!customer.getBusinessProfile().getOwner().getId().equals(owner.getId())) {
            logger.warn("Unauthorized update attempt to customerId={} by userId={}", customerId, owner.getId());
            throw new RuntimeException("Not authorized");
        }

        customer.setName(dto.getName());
        customer.setEmail(dto.getEmail());
        customer.setPhone(dto.getPhone());
        customer.setRelationshipType(dto.getRelationshipType());
        customer.setNotes(dto.getNotes());

        Customer updatedCustomer = customerRepository.save(customer);
        logger.info("Customer updated with id={}", updatedCustomer.getId());
        return updatedCustomer;
    }

    public void deleteCustomer(Long customerId, Users owner) {
        logger.info("Attempting to delete customerId={} by ownerId={}", customerId, owner.getId());
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> {
                    logger.error("Customer not found for id={}", customerId);
                    return new RuntimeException("Customer not found");
                });

        if (!customer.getBusinessProfile().getOwner().getId().equals(owner.getId())) {
            logger.warn("Unauthorized delete attempt to customerId={} by userId={}", customerId, owner.getId());
            throw new RuntimeException("Not authorized");
        }

        customerRepository.delete(customer);
        logger.info("Customer deleted with id={}", customerId);
    }
}
