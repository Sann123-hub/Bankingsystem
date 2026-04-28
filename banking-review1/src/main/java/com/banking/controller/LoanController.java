package com.banking.controller;

import com.banking.model.Loan;
import com.banking.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class LoanController {

    private final LoanService loanService;

    /** POST /api/loans/apply */
    @PostMapping("/apply")
    public ResponseEntity<Loan> apply(@RequestBody Map<String, Object> body) {
        Long userId   = Long.parseLong(body.get("userId").toString());
        Double amount = Double.parseDouble(body.get("amount").toString());
        Integer tenure = Integer.parseInt(body.getOrDefault("tenureMonths", "12").toString());
        return ResponseEntity.ok(loanService.applyLoan(userId, amount, tenure));
    }

    /** PUT /api/loans/{loanId}/approve */
    @PutMapping("/{loanId}/approve")
    public ResponseEntity<Loan> approve(@PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.approveLoan(loanId));
    }

    /** PUT /api/loans/{loanId}/reject */
    @PutMapping("/{loanId}/reject")
    public ResponseEntity<Loan> reject(@PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.rejectLoan(loanId));
    }

    /** GET /api/loans/{loanId}/emi */
    @GetMapping("/{loanId}/emi")
    public ResponseEntity<Map<String, Object>> emi(@PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.calculateEmi(loanId));
    }

    /** GET /api/loans/user/{userId} */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Loan>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(loanService.getByUser(userId));
    }

    /** GET /api/loans */
    @GetMapping
    public ResponseEntity<List<Loan>> getAll() {
        return ResponseEntity.ok(loanService.getAll());
    }

    /** GET /api/loans/{loanId} */
    @GetMapping("/{loanId}")
    public ResponseEntity<Loan> getById(@PathVariable Long loanId) {
        return ResponseEntity.ok(loanService.getById(loanId));
    }
}
