package com.Credlify.demo.service;

import com.Credlify.demo.dto.LedgerEntryDTO;
import com.Credlify.demo.model.*;
import com.Credlify.demo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LedgerService {
    private final String uploadDir = System.getProperty("user.home") + "/uploads";

    private final LedgerRepository ledgerRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final CustomerRepository customerRepository;
    private final UsersRepository usersRepository;
    private final AuditLogRepository auditLogRepository;
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public Ledger createLedgerForCustomer(Long customerId, Double openingBalance, Authentication authentication) {
        String username = authentication.getName();
        Users owner = usersRepository.findByUsername(username);
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        if (!customer.getBusinessProfile().getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Not authorized");
        }

        Ledger ledger = new Ledger();
        ledger.setCustomer(customer);
        ledger.setOpeningBalance(openingBalance);
        ledger.setEntries(new ArrayList<>());
        ledger = ledgerRepository.save(ledger);

        if (ledger.getCurrentBalance() == null) {
            ledger.setCurrentBalance(ledger.getOpeningBalance());
        }
        customer.getLedger().add(ledger);
        customerRepository.save(customer);
        AuditLog log = new AuditLog();
        log.setAction("ADD_LEDGER_ENTRY");
        log.setEntityName("LedgerEntry");
        log.setEntityId(ledger.getId());
        log.setPerformedBy(authentication.getName());
        log.setTimestamp(LocalDateTime.now());
        log.setDetails("Amount: " + ledger.getOpeningBalance() + ", Current Balance: " + ledger.getCurrentBalance());

        auditLogRepository.save(log);

        return ledger;
    }

    public String saveImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Image file is empty");
        }
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalFilename = image.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
            }
            String filename = System.currentTimeMillis() + "-" + java.util.UUID.randomUUID() + extension;
            Path filePath = uploadPath.resolve(filename);

            // Save file
            image.transferTo(filePath.toFile());

            // Return relative URL (adjust if serving differently)
            return "/uploads/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store image", e);
        }
    }

    public LedgerEntry addEntryToLedger(Long ledgerId, LedgerEntryDTO dto, MultipartFile image, Authentication authentication) throws Exception {
        Optional<Ledger> ledgerOpt = ledgerRepository.findById(ledgerId);
        if (ledgerOpt.isEmpty()) {
            throw new IllegalArgumentException("Ledger not found for id: " + ledgerId);
        }
        Ledger ledger = ledgerOpt.get();

        LedgerEntry entry = new LedgerEntry();
        entry.setAmount(dto.getAmount());
        entry.setType(dto.getType());
        entry.setStatus(dto.getStatus());
        entry.setDueDate(dto.getDueDate());
        entry.setCreatedAt(LocalDateTime.now());
        entry.setUpdatedAt(LocalDateTime.now());
        entry.setLedger(ledger);

        if (image != null && !image.isEmpty()) {
            String imageUrl = saveImage(image);
            entry.setImageUrl(imageUrl);
        }

        AuditLog log = new AuditLog();
        log.setAction("UPDATE_LEDGER_ENTRY");
        log.setEntityName("LedgerEntry");
        log.setEntityId(ledger.getId());
        log.setPerformedBy(authentication.getName());
        log.setTimestamp(LocalDateTime.now());
        log.setDetails("Amount: " + dto.getAmount() + ", Type: " + dto.getType());

        auditLogRepository.save(log);
        String imagePath = LedgerImageGenerator.generateImageForEntry(log, uploadDir);
        entry.setImageUrl(imagePath);
        return ledgerEntryRepository.save(entry);
    }

    public Ledger getLedgerForCustomer(Long customerId, Long ledgerId, Authentication authentication) {
        String username = authentication.getName();
        Users owner = usersRepository.findByUsername(username);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        if (!customer.getBusinessProfile().getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Not authorized");
        }

        List<Ledger> ledgers = customer.getLedger();

        Ledger ledger = ledgers.stream()
                .filter(l -> l.getId().equals(ledgerId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Ledger not found for customer"));

        return ledger;
    }

    public List<Ledger> getAllLedgersForOwner(Authentication authentication) {
        String username = authentication.getName();
        Users owner = usersRepository.findByUsername(username);

        List<Customer> customers = customerRepository.findByBusinessProfile_Owner_Id(owner.getId());

        List<Ledger> allLedgers = new ArrayList<>();
        for (Customer customer : customers) {
            if (customer.getLedger() != null) {
                allLedgers.addAll(customer.getLedger());
            }
        }
        return allLedgers;
    }

    public List<LedgerEntry> getAllLedgerEntryById(Long ledgerId, Authentication authentication) {
        String username = authentication.getName();
        Users owner = usersRepository.findByUsername(username);
        if (owner == null) {
            throw new RuntimeException("Authenticated user not found");
        }

        Ledger ledger = ledgerRepository.findById(ledgerId)
                .orElseThrow(() -> new RuntimeException("Ledger not found"));

        Customer customer = ledger.getCustomer();
        BusinessProfile businessProfile = customer.getBusinessProfile();

        if (!businessProfile.getOwner().getId().equals(owner.getId())) {
            throw new RuntimeException("Not authorized to view these ledger entries");
        }

        return ledger.getEntries();
    }

}
