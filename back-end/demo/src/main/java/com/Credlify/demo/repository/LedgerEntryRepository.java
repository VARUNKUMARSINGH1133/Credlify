package com.Credlify.demo.repository;

import com.Credlify.demo.model.LedgerEntry;
import com.Credlify.demo.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
    List<LedgerEntry> findByLedger_Customer_Id(Long customerId);
    List<LedgerEntry> findByLedger_Id(Long LedgerId);
    List<LedgerEntry> findByLedgerIdAndStatus(Long ledgerId, PaymentStatus status);
    List<LedgerEntry> findByLedgerId(Long ledgerId);
    List<LedgerEntry> findByStatus(PaymentStatus status);
}

