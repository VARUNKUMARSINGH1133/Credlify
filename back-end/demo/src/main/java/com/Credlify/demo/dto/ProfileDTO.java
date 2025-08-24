package com.Credlify.demo.dto;

import com.Credlify.demo.model.Users;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDTO {

    private Long id;
    private String username;
    private String email;
    private String phone;
    private String role;
    private boolean isAccountVerified;
    private List<BusinessProfileDTO> businessProfiles;
}
