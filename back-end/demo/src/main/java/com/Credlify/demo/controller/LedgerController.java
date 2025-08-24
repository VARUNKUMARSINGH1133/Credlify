package com.Credlify.demo.controller;

import com.Credlify.demo.dto.LedgerDTO;
import com.Credlify.demo.dto.LedgerEntryDTO;
import com.Credlify.demo.dto.LedgerEntryResponseDTO;
import com.Credlify.demo.model.Ledger;
import com.Credlify.demo.model.LedgerEntry;
import com.Credlify.demo.model.PaymentStatus;
import com.Credlify.demo.model.Transactions;
import com.Credlify.demo.service.LedgerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class LedgerController {

    private final LedgerService ledgerService;

    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/createledger")
    public ResponseEntity<Ledger> createLedger(@RequestBody LedgerDTO dto, Authentication authentication) {
        Ledger ledger = ledgerService.createLedgerForCustomer(dto.getCustomerId(), dto.getOpeningBalance(),authentication);
        return ResponseEntity.ok(ledger);
    }

    @PostMapping("/ledgers/{ledgerId}/entries")
    public ResponseEntity<LedgerEntryResponseDTO> addEntryToLedger(
            @PathVariable Long ledgerId,
            @RequestPart("amount") Double amount,
            @RequestPart("type") String type,
            @RequestPart("status") String status,
            @RequestPart("dueDate") String dueDate,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Authentication authentication) throws Exception {

        LedgerEntryDTO dto = new LedgerEntryDTO();
        dto.setAmount(amount);
        dto.setType(Transactions.valueOf(type));
        dto.setStatus(PaymentStatus.valueOf(status));
        dto.setDueDate(LocalDate.parse(dueDate));

        LedgerEntry entry = ledgerService.addEntryToLedger(ledgerId, dto, image, authentication);

        LedgerEntryResponseDTO responseDto = LedgerEntryResponseDTO.fromEntity(entry);

        return ResponseEntity.ok(responseDto);
    }

    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/getallledgerentry/{ledgerId}")
    public ResponseEntity<List<LedgerEntry>> getAllLedgerEntryById(@PathVariable Long ledgerId,Authentication authentication){
        List<LedgerEntry> ledgerEntry=ledgerService.getAllLedgerEntryById(ledgerId,authentication);
        return ResponseEntity.ok(ledgerEntry);
    }


    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/getallledger")
    public ResponseEntity<List<Ledger>> getAllLedger(Authentication authentication){
        List<Ledger> ledger= ledgerService.getAllLedgersForOwner( authentication);
        return ResponseEntity.ok(ledger);
    }
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/customerledger/{customerId}/{ledgerId}")
    public ResponseEntity<Ledger> getLedgerForCustomer(
            @PathVariable Long customerId,@PathVariable Long ledgerId,Authentication authentication) {
        Ledger ledger = ledgerService.getLedgerForCustomer(customerId,ledgerId, authentication);
        return ResponseEntity.ok(ledger);
    }
}
