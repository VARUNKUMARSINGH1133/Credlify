package com.Credlify.demo.controller;

import com.Credlify.demo.model.Role;
import com.Credlify.demo.model.Users;
import com.Credlify.demo.repository.BusinessProfileRepository;
import com.Credlify.demo.repository.CustomerRepository;
import com.Credlify.demo.repository.UsersRepository;
import com.Credlify.demo.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class AdminController {
    private final BusinessProfileRepository businessProfileRepository;
    private final CustomerRepository customerRepository;
    private final UsersRepository usersRepository;
    @Autowired
    private AdminService adminService;
    @Autowired
    public AdminController(
            BusinessProfileRepository businessProfileRepository,
            UsersRepository usersRepository,
            CustomerRepository customerRepository
    ) {
        this.businessProfileRepository = businessProfileRepository;
        this.usersRepository = usersRepository;
        this.customerRepository = customerRepository;
    }
    @PostMapping("/register")
    public Users register(@RequestBody Users user) {
        return adminService.register(user);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Users user) {
        System.out.println(user);
        String token = adminService.verify(user);

        if (!"Failure".equals(token)) {
            Map<String, String> response = new HashMap<>();
            response.put("token", token);
            return ResponseEntity.ok(response);
        } else {
            Map<String, String> response = new HashMap<>();
            response.put("error", "Invalid credentials");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add-owner")
    public Users addOwner(@RequestBody Users user) {
        return adminService.addOwner(user);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete-owner/{id}")
    public String deleteOwner(@PathVariable Long id) {
        return adminService.deleteOwner(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/verify-account/{userId}")
    public ResponseEntity<?> verifyOrDeleteAccount(
            @PathVariable Long userId,
            @RequestParam("action") String action
    ) {
        String result = adminService.verifyOrDeleteAccount(userId, action);

        switch (result) {
            case "User not found":
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
            case "Invalid action":
                return ResponseEntity.badRequest().body(result);
            default:
                return ResponseEntity.ok(result);
        }
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-user/{id}")
    public ResponseEntity<Users>getUserById(@PathVariable Long id){
        return adminService.getUserById(id);
    }
    @GetMapping("/profile/me/{id}")
    public ResponseEntity<Users> getProfile(@PathVariable Long id, Authentication authentication) {
        Users userProfile = adminService.getProfile(id, authentication);
        if (userProfile == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(userProfile); // <-- This will be serialized to JSON
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get-user")
    public ResponseEntity<List<Users>>getUser(){
        return adminService.getUser();
    }
    @GetMapping("/api/admin/metrics")
    public Map<String, Long> getMetrics() {
        long businessCount = businessProfileRepository.count();
        long ownerCount = usersRepository.countByRole(Role.OWNER);
        long staffCount = usersRepository.countByRole(Role.STAFF);
        long customerCount = customerRepository.count();
        return Map.of(
                "businessCount", businessCount,
                "ownerCount", ownerCount,
                "staffCount", staffCount,
                "customerCount", customerCount
        );
    }
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> analytics(Authentication authentication) {
        Map<String, Object> result = adminService.analytics(authentication);
        return ResponseEntity.ok(result); // 200 OK with your analytics data
    }
}
