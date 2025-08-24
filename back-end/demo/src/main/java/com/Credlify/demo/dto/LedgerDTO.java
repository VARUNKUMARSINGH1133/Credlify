package com.Credlify.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class LedgerDTO {
    private Long customerId;
    private Double openingBalance;
}