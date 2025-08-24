package com.Credlify.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "business_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private Users owner;
    private String businessName;
    private String address;
    @Column(unique = true)
    @Email
    private String contactEmail;
    @Column(length = 15)
    @Pattern(regexp = "\\d{7,15}", message = "Phone number must be 7 to 15 digits")
    private String contactPhone;
    @JsonIgnore
    @ManyToMany(mappedBy = "businessProfiles")
    private List<Users> users;
}

