package com.Credlify.demo.dto;

import com.Credlify.demo.model.LedgerEntry;
import lombok.Data;

@Data
public class LedgerEntryResponseDTO {
    private Long id;
    private Double amount;
    private String type;
    private String status;
    private String dueDate;
    private String createdAt;
    private String updatedAt;
    private String imageUrl;


    public static LedgerEntryResponseDTO fromEntity(LedgerEntry entry) {
        LedgerEntryResponseDTO dto = new LedgerEntryResponseDTO();
        dto.setId(entry.getId());
        dto.setAmount(entry.getAmount());
        dto.setType(entry.getType().name());
        dto.setStatus(entry.getStatus().name());
        dto.setDueDate(entry.getDueDate().toString());
        dto.setCreatedAt(entry.getCreatedAt().toString());
        dto.setUpdatedAt(entry.getUpdatedAt().toString());
        dto.setImageUrl(entry.getImageUrl());
        return dto;
    }
}
