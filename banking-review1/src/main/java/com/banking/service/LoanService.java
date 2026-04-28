package com.banking.service;

import com.banking.exception.*;
import com.banking.model.Loan;
import com.banking.model.User;
import com.banking.repository.LoanRepository;
import com.banking.repository.UserRepository;
import com.banking.thread.AuditLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final AuditLogger auditLogger;

    @Transactional
    public Loan applyLoan(Long userId, Double amount, Integer tenureMonths) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        if (amount < 1000) throw new InvalidOperationException("Loan amount must be at least ₹1000.");
        if (tenureMonths == null || tenureMonths < 1)
            throw new InvalidOperationException("Tenure must be at least 1 month.");

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setAmount(amount);
        loan.setStatus("PENDING");
        loan.setTenureMonths(tenureMonths);
        Loan saved = loanRepository.save(loan);
        auditLogger.log("LOAN_APPLIED", "Loan #" + saved.getLoanId() + " by user " + userId);
        return saved;
    }

    @Transactional
    public Loan approveLoan(Long loanId) {
        Loan loan = getById(loanId);
        if (!"PENDING".equals(loan.getStatus()))
            throw new InvalidOperationException("Only PENDING loans can be approved. Current status: " + loan.getStatus());

        double emi = loan.getAmount() / loan.getTenureMonths();
        loan.setStatus("APPROVED");
        loan.setEmi(Math.round(emi * 100.0) / 100.0);
        Loan saved = loanRepository.save(loan);
        auditLogger.log("LOAN_APPROVED", "Loan #" + loanId + " approved. EMI=₹" + saved.getEmi());
        return saved;
    }

    @Transactional
    public Loan rejectLoan(Long loanId) {
        Loan loan = getById(loanId);
        if (!"PENDING".equals(loan.getStatus()))
            throw new InvalidOperationException("Only PENDING loans can be rejected.");
        loan.setStatus("REJECTED");
        Loan saved = loanRepository.save(loan);
        auditLogger.log("LOAN_REJECTED", "Loan #" + loanId + " rejected.");
        return saved;
    }

    public Map<String, Object> calculateEmi(Long loanId) {
        Loan loan = getById(loanId);
        if (!"APPROVED".equals(loan.getStatus()))
            throw new InvalidOperationException("Loan not approved yet. Status: " + loan.getStatus());
        return Map.of(
                "loanId", loan.getLoanId(),
                "amount", loan.getAmount(),
                "tenureMonths", loan.getTenureMonths(),
                "monthlyEmi", loan.getEmi()
        );
    }

    public List<Loan> getByUser(Long userId) {
        return loanRepository.findByUserUserId(userId);
    }

    public List<Loan> getAll() {
        return loanRepository.findAll();
    }

    public Loan getById(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + loanId));
    }
}
