package com.banking.controller;

import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.AccountService;
import com.banking.thread.TransactionProcessorRunnable;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AccountController {

    private final AccountService accountService;

    /** POST /api/accounts/create */
    @PostMapping("/create")
    public ResponseEntity<Account> create(@RequestBody Map<String, Object> body) {
        Long userId       = Long.parseLong(body.get("userId").toString());
        String type       = body.getOrDefault("accountType", "SAVINGS").toString();
        Double balance    = Double.parseDouble(body.getOrDefault("initialBalance", "0").toString());
        Double rate       = Double.parseDouble(body.getOrDefault("interestRate", "0").toString());
        return ResponseEntity.ok(accountService.createAccount(userId, type, balance, rate));
    }

    /** GET /api/accounts */
    @GetMapping
    public ResponseEntity<List<Account>> getAll() {
        return ResponseEntity.ok(accountService.getAll());
    }

    /** GET /api/accounts/{accountNo} */
    @GetMapping("/{accountNo}")
    public ResponseEntity<Account> getById(@PathVariable Long accountNo) {
        return ResponseEntity.ok(accountService.getById(accountNo));
    }

    /** GET /api/accounts/user/{userId} */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Account>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.getByUser(userId));
    }

    /** POST /api/accounts/{accountNo}/deposit */
    @PostMapping("/{accountNo}/deposit")
    public ResponseEntity<Account> deposit(@PathVariable Long accountNo,
                                            @RequestBody Map<String, Object> body) {
        Double amount = Double.parseDouble(body.get("amount").toString());
        String desc   = body.getOrDefault("description", "Deposit").toString();
        Account updated = accountService.deposit(accountNo, amount, desc);

        // Fire async notification thread (Runnable concept)
        String email = updated.getUser().getEmail();
        new Thread(new TransactionProcessorRunnable("DEPOSIT", accountNo, amount, email),
                "DepositNotif-" + accountNo).start();

        return ResponseEntity.ok(updated);
    }

    /** POST /api/accounts/{accountNo}/withdraw */
    @PostMapping("/{accountNo}/withdraw")
    public ResponseEntity<Account> withdraw(@PathVariable Long accountNo,
                                             @RequestBody Map<String, Object> body) {
        Double amount = Double.parseDouble(body.get("amount").toString());
        String desc   = body.getOrDefault("description", "Withdrawal").toString();
        Account updated = accountService.withdraw(accountNo, amount, desc);

        // Fire async notification thread (Runnable concept)
        String email = updated.getUser().getEmail();
        new Thread(new TransactionProcessorRunnable("WITHDRAW", accountNo, amount, email),
                "WithdrawNotif-" + accountNo).start();

        return ResponseEntity.ok(updated);
    }

    /** GET /api/accounts/{accountNo}/transactions */
    @GetMapping("/{accountNo}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable Long accountNo) {
        return ResponseEntity.ok(accountService.getTransactions(accountNo));
    }

    /** GET /api/accounts/{accountNo}/interest */
    @GetMapping("/{accountNo}/interest")
    public ResponseEntity<Map<String, Object>> getInterest(@PathVariable Long accountNo) {
        return ResponseEntity.ok(accountService.calculateInterest(accountNo));
    }
}
