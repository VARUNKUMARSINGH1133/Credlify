package com.Credlify.demo.service;
import com.Credlify.demo.config.UserPrincipal;
import com.Credlify.demo.model.*;
import com.Credlify.demo.repository.CustomerRepository;
import com.Credlify.demo.repository.LedgerEntryRepository;
import com.Credlify.demo.repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.*;
@Service

public class AdminService {
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);
    private Users users;

    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;
    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private JWTService jwtService;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public Users register(Users user) {
        logger.info("Attempting to register user with username: {}", user.getUsername());
        user.setAccountVerified(false);
        user.setPassword(encoder.encode(user.getPassword()));
        Users savedUser = usersRepository.save(user);
        logger.info("User registered successfully with username: {} and role: {}", savedUser.getUsername(), savedUser.getRole());
        return savedUser;
    }
    public String verify(Users user) {
        logger.info("Verifying user credentials for email: {}", user.getEmail());

        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));

        if (authentication.isAuthenticated()) {

            logger.info("Authentication successful for username: {}", user.getEmail());
            String token = jwtService.generateToken(usersRepository.findByEmail(user.getEmail()));
            logger.debug("Generated JWT token for username: {}", user.getEmail());
            return token;
        }
        logger.warn("Authentication failed for email: {}", user.getEmail());
        return "Failure";
    }
    public Users addOwner(Users user) {
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            logger.warn("Unauthorized attempt to add owner by non-admin user.");
            throw new AccessDeniedException("Only admins can add owners.");
        }

        logger.info("Admin adding owner with username: {}", user.getUsername());
        user.setAccountVerified(true);
        user.setPassword(encoder.encode(user.getPassword()));
        return usersRepository.save(user);
    }
    public String deleteOwner(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();
        boolean isAdmin = userDetails.getRole() == Role.ADMIN;
        if (!isAdmin && !userDetails.getId().equals(id)) {
            throw new AccessDeniedException("You are not authorized to view this profile.");
        }
        Users owner = usersRepository.findById(id).orElseThrow();
        if (owner != null) {
            usersRepository.delete(owner);
            logger.info("Owner deleted: {}", id);
            return "Owner deleted";
        } else {
            logger.warn("Owner not found: {}", id);
            return "Owner not found";
        }
    }
    public String verifyOrDeleteAccount(Long userId, String action) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();

        boolean isAdmin = userDetails.getRole() == Role.ADMIN;
        if (!isAdmin) {
            throw new AccessDeniedException("You are not authorized to verify or delete this profile.");
        }
        Optional<Users> userOpt = usersRepository.findById(userId);
        if (!userOpt.isPresent()) {
            return "User not found";
        }
        Users user = userOpt.get();

        if ("verify".equalsIgnoreCase(action)) {
            user.setAccountVerified(true);
            usersRepository.save(user);
            return "User account verified";
        } else if ("delete".equalsIgnoreCase(action)) {
            usersRepository.delete(user);
            return "User account deleted";
        } else {
            return "Invalid action";
        }
    }

    public ResponseEntity<Users> getUserById(Long id) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();

        boolean isAdmin = userDetails.getRole() == Role.ADMIN;
        if (!isAdmin && !userDetails.getId().equals(id)) {
            throw new AccessDeniedException("You are not authorized to view this profile.");
        }
        Users user = usersRepository.findById(id)
                .orElseThrow();
        return ResponseEntity.ok(user);
    }

    public Users getProfile(Long id, Authentication authentication) {
        String email = null;

        if (authentication.getPrincipal() instanceof UserPrincipal userDetails) {
            email = userDetails.getEmail();
        }

        if (email == null) {
            throw new AccessDeniedException("Not authenticated");
        }

        Users user = usersRepository.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        if (!user.getId().equals(id)) {
            throw new AccessDeniedException("You are not authorized to access this profile");
        }

        return user;
    }

    public ResponseEntity<List<Users>> getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userDetails = (UserPrincipal) authentication.getPrincipal();

        boolean isAdmin = userDetails.getRole() == Role.ADMIN;
        if (!isAdmin) {
            throw new AccessDeniedException("You are not authorized to view this profile.");
        }
        List<Users>user= usersRepository.findAll();
        return ResponseEntity.ok(user);
    }
    public Map<String, Object> analytics(Authentication authentication) {
        Map<String, Object> dashboard = new HashMap<>();
        long totalReceivables = 0L;
        long totalPayables = 0L;
        long cashFlow = 0L;
        List<LedgerEntry> overdueEntries = new ArrayList<>();

        // For top customer calculation
        Map<Customer, Integer> paidCountPerCustomer = new HashMap<>();

        List<LedgerEntry> entries = ledgerEntryRepository.findAll();
        LocalDate today = LocalDate.now();

        for (LedgerEntry entry : entries) {
            Double amount = entry.getAmount();
            if (amount == null) continue;

            Transactions type = entry.getType();
            if (type == null) continue;

            LocalDate dueDate = entry.getDueDate();
            PaymentStatus status = entry.getStatus();

            // Identify overdue entries
            boolean isOverdue = dueDate != null && dueDate.isBefore(today)
                    && status != PaymentStatus.PAID;

            if (isOverdue) {
                overdueEntries.add(entry);
            }

            // Existing logic for cash flow, receivables, payables
            if (type == Transactions.CREDIT) {
                totalReceivables += amount.longValue();
                cashFlow += amount.longValue();
            } else if (type == Transactions.DEBIT) {
                totalPayables += amount.longValue();
                cashFlow -= amount.longValue();
            }

            // Count PAID entries per customer
            if (status == PaymentStatus.PAID && entry.getLedger() != null && entry.getLedger().getCustomer() != null) {
                Customer customer = entry.getLedger().getCustomer();
                paidCountPerCustomer.put(customer, paidCountPerCustomer.getOrDefault(customer, 0) + 1);
            }
        }

        // Find the single top customer by PAID count
        Customer topCustomer = null;
        int maxPaid = 0;
        for (Map.Entry<Customer, Integer> entry : paidCountPerCustomer.entrySet()) {
            if (entry.getValue() > maxPaid) {
                maxPaid = entry.getValue();
                topCustomer = entry.getKey();
            }
        }

        // You can customize what you return about the customer
        if (topCustomer != null) {
            Map<String, Object> topCustomerInfo = new HashMap<>();
            topCustomerInfo.put("id", topCustomer.getId());
            topCustomerInfo.put("name", topCustomer.getName()); // Adjust field as needed
            topCustomerInfo.put("paidCount", maxPaid);
            dashboard.put("topPaidCustomer", topCustomerInfo);
        } else {
            dashboard.put("topPaidCustomer", null);
        }

        dashboard.put("totalReceivables", totalReceivables);
        dashboard.put("totalPayables", totalPayables);
        dashboard.put("cashFlow", cashFlow);
        dashboard.put("overdueEntries", overdueEntries);

        return dashboard;
    }
}
