package com.Credlify.demo.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.util.List;
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(onlyExplicitlyIncluded = true)
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 15)
    @Pattern(regexp = "\\d{7,15}", message = "Phone number must be 7 to 15 digits")
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 10)
    private Role role;

    private boolean isAccountVerified = false;

    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(
            name = "user_business_profiles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "business_profile_id")
    )
    private List<BusinessProfile> businessProfiles;

    @ToString.Include(name = "businessProfiles")
    public String businessProfilesSummary() {
        if (businessProfiles == null || businessProfiles.isEmpty()) {
            return "[]";
        }
        return businessProfiles.stream()
                .map(bp -> "BusinessProfile{id=" + bp.getId() + ", name=" + bp.getBusinessName() + "}")
                .toList()
                .toString();
    }
}
