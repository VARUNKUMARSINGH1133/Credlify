package com.Credlify.demo.dto;

import com.Credlify.demo.model.PaymentStatus;
import com.Credlify.demo.model.Transactions;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LedgerEntryDTO {
    private Double amount;
    private Transactions type;
    private PaymentStatus status;
    private LocalDate dueDate;
    private Long customerId;
    private String imageUrl;
}
