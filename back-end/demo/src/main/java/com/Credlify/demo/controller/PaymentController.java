package com.Credlify.demo.controller;


import com.Credlify.demo.dto.LedgerEntryDTO;
import com.Credlify.demo.model.Ledger;
import com.Credlify.demo.model.LedgerEntry;
import com.Credlify.demo.model.PaymentStatus;
import com.Credlify.demo.service.PaymentService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ByteArrayResource;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RequiredArgsConstructor
@RestController
public class PaymentController {
    private final PaymentService paymentService;

    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/entries/{ledgerId}")
    public ResponseEntity<LedgerEntry> recordPayment(
            @PathVariable Long ledgerId,
            @RequestBody LedgerEntryDTO dto, Authentication authentication) throws Exception {
        LedgerEntry entry = paymentService.recordPayment(ledgerId, dto,authentication);
        return ResponseEntity.ok(entry);
    }
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/getledgerbyid/{ledgerId}")
    public ResponseEntity<Ledger> getLedgerById(@PathVariable Long ledgerId,Authentication authentication){
        Ledger ledger= paymentService.getLedgerById(ledgerId, authentication);
        return ResponseEntity.ok(ledger);
    }
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/balance/{ledgerId}")
    public ResponseEntity<Double> getOutstandingBalance(@PathVariable Long ledgerId,Authentication authentication) {
        Double balance = paymentService.getOutstandingBalance(ledgerId,authentication);
        return ResponseEntity.ok(balance);
    }
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/entries/status/{ledgerId}/{status}")
    public ResponseEntity<List<LedgerEntry>> getEntriesByStatus(
            @PathVariable Long ledgerId,
            @PathVariable PaymentStatus status,Authentication authentication) {
        List<LedgerEntry> entries = paymentService.getEntriesByStatus(ledgerId, status,authentication);
        return ResponseEntity.ok(entries);
    }
    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/entries/update-overdue")
    public ResponseEntity<Void> updateOverdueStatuses(Authentication authentication) {
        paymentService.updateOverdueStatuses(authentication);
        return ResponseEntity.ok().build();
    }
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/ledger/{ledgerId}/export/csv")
    public ResponseEntity<Resource> exportCsv(@PathVariable Long ledgerId, Authentication authentication) {
        List<LedgerEntry> entries = paymentService.getEntriesForExport(ledgerId, authentication);
        String csv = paymentService.exportTransactionsToCSV(entries);

        Path dir = Paths.get("/tmp");
        if (!Files.exists(dir)) {
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
        Path path = dir.resolve("transactions_" + ledgerId + ".csv");
        try {
            Files.write(path, csv.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

        ByteArrayResource resource = new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource);
    }

    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/reminders/sms")
    public String sendSmsReminders(Authentication authentication) {
        paymentService.sendPaymentReminders(authentication);
        return "Payment SMS reminders sent (test mode).";
    }
}
