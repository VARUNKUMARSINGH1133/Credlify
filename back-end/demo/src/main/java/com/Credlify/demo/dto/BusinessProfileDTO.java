package com.Credlify.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessProfileDTO {
    private Long id;
    private String businessName;
    private Long ownerId;
    private String address;
    private String contactEmail;
    private String contactPhone;

}


