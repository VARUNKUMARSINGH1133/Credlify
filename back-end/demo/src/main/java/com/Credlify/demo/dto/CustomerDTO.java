package com.Credlify.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDTO {
    private String name;
    private String email;
    private String password;
    private String phone;
    private Long businessId;
    private String relationshipType;
    private String notes;
}