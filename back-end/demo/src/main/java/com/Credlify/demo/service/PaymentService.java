package com.Credlify.demo.service;

import com.Credlify.demo.dto.LedgerEntryDTO;
import com.Credlify.demo.model.*;
import com.Credlify.demo.repository.AuditLogRepository;
import com.Credlify.demo.repository.LedgerEntryRepository;
import com.Credlify.demo.repository.LedgerRepository;
import com.Credlify.demo.repository.UsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final String uploadDir = System.getProperty("user.dir") + "/uploads";

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    private final AuditLogRepository auditLogRepository;
    private final LedgerRepository ledgerRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final UsersRepository usersRepository;
    private final SmsService smsService; // <-- Add this


    private void authorizeAccess(Long ledgerId, Authentication authentication) {
        String username = authentication.getName();
        logger.info("Authorizing access for user={} to ledgerId={}", username, ledgerId);
        Users currentUser = usersRepository.findByUsername(username);

        Ledger ledger = ledgerRepository.findById(ledgerId)
                .orElseThrow(() -> {
                    logger.error("Ledger not found for id={}", ledgerId);
                    return new RuntimeException("Ledger not found");
                });

        Customer customer = ledger.getCustomer();

        boolean isOwner = customer.getBusinessProfile().getOwner().getId().equals(currentUser.getId());
        boolean isCustomer = customer.getId().equals(currentUser.getId());

        if (!isOwner && !isCustomer) {
            logger.warn("Unauthorized access attempt by user={} to ledgerId={}", username, ledgerId);
            throw new RuntimeException("Not authorized to access this ledger");
        }
    }

    public LedgerEntry recordPayment(Long ledgerId, LedgerEntryDTO dto, Authentication authentication) throws Exception {
        logger.info("Recording payment for ledgerId={} by user={}", ledgerId, authentication.getName());
        authorizeAccess(ledgerId, authentication);

        Ledger ledger = ledgerRepository.findById(ledgerId)
                .orElseThrow(() -> {
                    logger.error("Ledger not found for id={}", ledgerId);
                    return new RuntimeException("Ledger not found");
                });

        LedgerEntry entry = new LedgerEntry();
        entry.setAmount(dto.getAmount());
        entry.setType(dto.getType());
        entry.setCreatedAt(LocalDateTime.now());
        entry.setUpdatedAt(LocalDateTime.now());
        entry.setLedger(ledger);

        double currentBalance = (ledger.getCurrentBalance() == null ? ledger.getOpeningBalance() : ledger.getCurrentBalance());
        if (dto.getType() == Transactions.CREDIT) {
            currentBalance += dto.getAmount();
            entry.setDueDate(dto.getDueDate());
        } else if (dto.getType() == Transactions.DEBIT) {
            currentBalance -= dto.getAmount();
            if (currentBalance < 0) {
                logger.warn("Debit would result in negative balance for ledgerId={}. Transaction aborted.", ledgerId);
                throw new RuntimeException("Debit would result in zero or negative balance. Transaction aborted.");
            }
        }

        Double openingBalance = ledger.getOpeningBalance();
        ledger.setCurrentBalance(currentBalance);
        if (currentBalance > openingBalance) {
            ledger.setOpeningBalance(currentBalance);
        }

        LocalDate dueDate = entry.getDueDate();
        LocalDate today = LocalDate.now();

        if (currentBalance == 0) {
            entry.setStatus(PaymentStatus.PAID);
            ledger.setSettled(true);
        } else if (dueDate != null && currentBalance > 0 && dueDate.isBefore(today)) {
            entry.setStatus(PaymentStatus.OVERDUE);
            ledger.setSettled(false);
        } else if (currentBalance > 0) {
            entry.setStatus(PaymentStatus.PENDING);
            ledger.setSettled(false);
        }

        ledgerEntryRepository.save(entry);
        ledgerRepository.save(ledger);

        logger.info("Payment recorded: entryId={}, ledgerId={}, amount={}, type={}", entry.getId(), ledgerId, dto.getAmount(), dto.getType());

        AuditLog log = new AuditLog();
        log.setAction("RECORD_PAYMENT");
        log.setEntityName("Record Payment");
        log.setEntityId(ledger.getId());
        log.setPerformedBy(authentication.getName());
        log.setTimestamp(LocalDateTime.now());
        log.setDetails("Amount: " + dto.getAmount() + ", Type: " + dto.getType());
        auditLogRepository.save(log);

        String imagePath = LedgerImageGenerator.generateImageForEntry(log, uploadDir);
        System.out.println("Image generated at: " + imagePath);

        entry.setImageUrl(imagePath);
        return entry;
    }

    @Transactional
    public void updateOverdueStatuses(Authentication authentication) {
        String username = authentication.getName();
        logger.info("Updating overdue statuses by user={}", username);
        Users currentUser = usersRepository.findByUsername(username);

        LocalDate today = LocalDate.now();
        List<LedgerEntry> pendingEntries = ledgerEntryRepository.findByStatus(PaymentStatus.PENDING);

        int updatedCount = 0;
        for (LedgerEntry entry : pendingEntries) {
            Ledger ledger = entry.getLedger();
            Customer customer = ledger.getCustomer();
            Users owner = customer.getBusinessProfile().getOwner();

            if (!owner.getId().equals(currentUser.getId())) {
                continue;
            }

            if (entry.getDueDate() != null && entry.getDueDate().isBefore(today)) {
                entry.setStatus(PaymentStatus.OVERDUE);
                entry.setUpdatedAt(LocalDateTime.now());
                ledgerEntryRepository.save(entry);
                updatedCount++;
            }
        }
        logger.info("Overdue statuses updated for {} entries by user={}", updatedCount, username);

        AuditLog log = new AuditLog();
        log.setAction("CHECKING_FOR_OVERDUE");
        log.setEntityName("LedgerEntry");
        log.setPerformedBy(authentication.getName());
        log.setTimestamp(LocalDateTime.now());
    }

    public Double getOutstandingBalance(Long ledgerId, Authentication authentication) {
        logger.info("Fetching outstanding balance for ledgerId={} by user={}", ledgerId, authentication.getName());
        authorizeAccess(ledgerId, authentication);
        Ledger ledger = ledgerRepository.findById(ledgerId)
                .orElseThrow(() -> {
                    logger.error("Ledger not found for id={}", ledgerId);
                    return new RuntimeException("Ledger not found");
                });
        logger.info("Outstanding balance for ledgerId={} is {}", ledgerId, ledger.getCurrentBalance());
        return ledger.getCurrentBalance();
    }

    public List<LedgerEntry> getEntriesByStatus(Long ledgerId, PaymentStatus status, Authentication authentication) {
        logger.info("Fetching entries for ledgerId={} with status={} by user={}", ledgerId, status, authentication.getName());
        authorizeAccess(ledgerId, authentication);
        List<LedgerEntry> entries = ledgerEntryRepository.findByLedgerIdAndStatus(ledgerId, status);
        logger.info("Found {} entries for ledgerId={} with status={}", entries.size(), ledgerId, status);
        return entries;
    }

    public String exportTransactionsToCSV(List<LedgerEntry> entries) {
        logger.info("Exporting {} transactions to CSV", entries.size());
        StringBuilder sb = new StringBuilder();
        sb.append("Date,Type,Amount,Status,Due Date\n");
        for (LedgerEntry entry : entries) {
            sb.append(entry.getCreatedAt() != null ? entry.getCreatedAt().toLocalDate() : "")
                    .append(",");
            sb.append(entry.getType()).append(",");
            sb.append(entry.getAmount()).append(",");
            sb.append(entry.getStatus()).append(",");
            sb.append(entry.getDueDate() != null ? entry.getDueDate() : "").append("\n");
        }
        logger.info("CSV export completed");
        return sb.toString();
    }

    public List<LedgerEntry> getEntriesForExport(Long ledgerId, Authentication authentication) {
        logger.info("Fetching entries for export for ledgerId={} by user={}", ledgerId, authentication.getName());
        Ledger ledger = ledgerRepository.findById(ledgerId)
                .orElseThrow(() -> {
                    logger.error("Ledger not found for id={}", ledgerId);
                    return new RuntimeException("Ledger not found");
                });

        String username = authentication.getName();
        Users currentUser = usersRepository.findByUsername(username);

        Customer customer = ledger.getCustomer();
        boolean isOwner = customer.getBusinessProfile().getOwner().getId().equals(currentUser.getId());

        if (!isOwner) {
            logger.warn("Unauthorized export attempt by user={} for ledgerId={}", username, ledgerId);
            throw new RuntimeException("Not authorized to export entries for this ledger");
        }

        List<LedgerEntry> entries = ledgerEntryRepository.findByLedgerId(ledgerId);
        logger.info("Found {} entries for export for ledgerId={}", entries.size(), ledgerId);
        return entries;
    }

    public Ledger getLedgerById(Long ledgerId, Authentication authentication) {
        logger.info("Fetching ledger by id={} for user={}", ledgerId, authentication.getName());
        Ledger ledger = ledgerRepository.findById(ledgerId)
                .orElseThrow(() -> {
                    logger.error("Ledger not found for id={}", ledgerId);
                    return new RuntimeException("Ledger not found");
                });

        String username = authentication.getName();
        Users currentUser = usersRepository.findByUsername(username);

        Customer customer = ledger.getCustomer();
        boolean isOwner = customer.getBusinessProfile().getOwner().getId().equals(currentUser.getId());

        if (!isOwner) {
            logger.warn("Unauthorized ledger fetch attempt by user={} for ledgerId={}", username, ledgerId);
            throw new RuntimeException("Not authorized to export entries for this ledger");
        }
        logger.info("Ledger fetched with id={}", ledgerId);
        return ledger;
    }
    public void sendPaymentReminders(Authentication authentication) {
        String username = authentication.getName();
        Users currentUser = usersRepository.findByUsername(username);

        List<Ledger> ledgers = ledgerRepository.findAll().stream()
                .filter(ledger -> ledger.getCustomer().getBusinessProfile().getOwner().getId().equals(currentUser.getId()))
                .collect(Collectors.toList());

        for (Ledger ledger : ledgers) {
            Customer customer = ledger.getCustomer();
            List<LedgerEntry> entries = ledger.getEntries();

            for (LedgerEntry entry : entries) {
                if (entry.getStatus() == PaymentStatus.PENDING || entry.getStatus() == PaymentStatus.OVERDUE) {
                    String smsMessage = String.format(
                            "Dear %s, your payment of %.2f is %s. Due date: %s.",
                            customer.getName(),
                            entry.getAmount(),
                            entry.getStatus().name().toLowerCase(),
                            entry.getDueDate() != null ? entry.getDueDate().toString() : "N/A"
                    );
                    smsService.sendSms(customer.getPhone(), smsMessage);
                    logger.info("SMS reminder sent for ledgerEntryId={} to customer={}", entry.getId(), customer.getPhone());
                }
            }
        }
    }
}
