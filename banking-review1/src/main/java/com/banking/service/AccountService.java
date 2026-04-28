package com.banking.service;

import com.banking.exception.*;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.model.User;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import com.banking.repository.UserRepository;
import com.banking.thread.AuditLogger;
import com.banking.thread.InterestCalculatorThread;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AuditLogger auditLogger;

    // Per-account locks to avoid synchronizing the whole service
    private final ConcurrentHashMap<Long, Object> accountLocks = new ConcurrentHashMap<>();

    private Object getLock(Long accountNo) {
        return accountLocks.computeIfAbsent(accountNo, k -> new Object());
    }

    // ── Create Account ───────────────────────────────────────────────────────
    @Transactional
    public Account createAccount(Long userId, String type, Double initialBalance, Double interestRate) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        if (initialBalance < 0) throw new InvalidOperationException("Initial balance cannot be negative.");

        Account account = new Account();
        account.setUser(user);
        account.setBalance(initialBalance);
        account.setAccountType(type.toUpperCase());
        account.setInterestRate(interestRate != null ? interestRate : 0.0);

        Account saved = accountRepository.save(account);

        // If DEPOSIT account, fire interest calc on background thread
        if ("DEPOSIT".equalsIgnoreCase(type)) {
            new InterestCalculatorThread(saved.getAccountNo(), saved.getBalance(), saved.getInterestRate()).start();
        }

        auditLogger.log("ACCOUNT_CREATED", "Account #" + saved.getAccountNo() + " for user " + userId);
        return saved;
    }

    // ── Deposit ──────────────────────────────────────────────────────────────
    @Transactional
    public Account deposit(Long accountNo, Double amount, String description) {
        if (amount <= 0) throw new InvalidOperationException("Deposit amount must be greater than 0.");

        synchronized (getLock(accountNo)) {
            Account account = accountRepository.findById(accountNo)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNo));

            account.setBalance(account.getBalance() + amount);
            accountRepository.save(account);

            saveTransaction(account, "DEPOSIT", amount, description);
            auditLogger.log("DEPOSIT", "₹" + amount + " deposited to account #" + accountNo);
            log.info("Deposit ₹{} -> account #{}", amount, accountNo);
            return account;
        }
    }

    // ── Withdraw ─────────────────────────────────────────────────────────────
    @Transactional
    public Account withdraw(Long accountNo, Double amount, String description) {
        if (amount <= 0) throw new InvalidOperationException("Withdrawal amount must be greater than 0.");

        synchronized (getLock(accountNo)) {
            Account account = accountRepository.findById(accountNo)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNo));

            if (account.getBalance() < amount) {
                throw new InsufficientFundsException(
                        "Insufficient funds. Balance: ₹" + account.getBalance() + ", Requested: ₹" + amount);
            }

            account.setBalance(account.getBalance() - amount);
            accountRepository.save(account);

            saveTransaction(account, "WITHDRAW", amount, description);
            auditLogger.log("WITHDRAW", "₹" + amount + " withdrawn from account #" + accountNo);
            log.info("Withdraw ₹{} from account #{}", amount, accountNo);
            return account;
        }
    }

    // ── Get accounts by user ─────────────────────────────────────────────────
    public List<Account> getByUser(Long userId) {
        return accountRepository.findByUserUserId(userId);
    }

    public Account getById(Long accountNo) {
        return accountRepository.findById(accountNo)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNo));
    }

    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    // ── Get transactions for account ─────────────────────────────────────────
    public List<Transaction> getTransactions(Long accountNo) {
        if (!accountRepository.existsById(accountNo))
            throw new ResourceNotFoundException("Account not found: " + accountNo);
        return transactionRepository.findByAccountAccountNoOrderByDateDesc(accountNo);
    }

    // ── Calculate interest (DEPOSIT accounts) ────────────────────────────────
    public Map<String, Object> calculateInterest(Long accountNo) {
        Account account = getById(accountNo);
        if (!"DEPOSIT".equalsIgnoreCase(account.getAccountType()))
            throw new InvalidOperationException("Interest calculation only for DEPOSIT accounts.");
        double interest = account.getBalance() * account.getInterestRate() / 100;
        return Map.of(
                "accountNo", accountNo,
                "balance", account.getBalance(),
                "interestRate", account.getInterestRate(),
                "annualInterest", Math.round(interest * 100.0) / 100.0
        );
    }

    // ── Private helper ───────────────────────────────────────────────────────
    private void saveTransaction(Account account, String type, Double amount, String description) {
        Transaction tx = new Transaction();
        tx.setAccount(account);
        tx.setType(type);
        tx.setAmount(amount);
        tx.setDate(LocalDateTime.now());
        tx.setDescription(description != null ? description : type);
        transactionRepository.save(tx);
    }
}
