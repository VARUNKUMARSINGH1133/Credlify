package com.Credlify.demo.dto;

import com.Credlify.demo.model.Role;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffDTO {
    private String username;
    private String password;
    private String email;
    private String phone;
    private Role role;
}