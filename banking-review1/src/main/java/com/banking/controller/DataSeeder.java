package com.banking.controller;

import com.banking.model.*;
import com.banking.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final EmployeeRepository employeeRepository;
    private final LoanRepository loanRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            // Seed Users
            User u1 = new User(null, "Alice Johnson", "alice@bank.com", "alice123", "USER");
            User u2 = new User(null, "Bob Smith",     "bob@bank.com",   "bob123",   "USER");
            u1 = userRepository.save(u1);
            u2 = userRepository.save(u2);

            // Seed Accounts
            Account a1 = new Account(null, 50000.0, "SAVINGS", 0.0, u1);
            Account a2 = new Account(null, 25000.0, "DEPOSIT", 6.5, u2);
            a1 = accountRepository.save(a1);
            a2 = accountRepository.save(a2);

            // Seed Transactions
            Transaction t1 = new Transaction(null, "DEPOSIT",  50000.0, java.time.LocalDateTime.now().minusDays(5), "Initial deposit", a1);
            Transaction t2 = new Transaction(null, "WITHDRAW",  5000.0, java.time.LocalDateTime.now().minusDays(2), "ATM withdrawal",  a1);
            transactionRepository.save(t1);
            transactionRepository.save(t2);

            // Seed Employee
            Employee e1 = new Employee(null, "Manager Raj", "MANAGER", "raj@bank.com");
            employeeRepository.save(e1);

            // Seed Loan
            Loan l1 = new Loan(null, 100000.0, "PENDING", null, 24, u1);
            loanRepository.save(l1);

            log.info("Demo data seeded. Login: alice@bank.com / alice123 or bob@bank.com / bob123");
        }
    }
}
