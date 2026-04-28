package com.banking.thread;

import lombok.extern.slf4j.Slf4j;

/**
 * InterestCalculatorThread extends Thread (Review 1 concept: multithreading).
 * When a DEPOSIT account is created, this thread runs in background
 * to compute and log the interest — without blocking the HTTP response.
 *
 * Concept: Multithreading via extending Thread class
 */
@Slf4j
public class InterestCalculatorThread extends Thread {

    private final Long accountNo;
    private final Double balance;
    private final Double interestRate;

    public InterestCalculatorThread(Long accountNo, Double balance, Double interestRate) {
        super("InterestCalc-Account-" + accountNo);
        this.accountNo = accountNo;
        this.balance = balance;
        this.interestRate = interestRate;
    }

    @Override
    public void run() {
        log.info("[Thread: {}] Starting interest calculation for Account #{}", getName(), accountNo);
        try {
            // Simulate computation time
            Thread.sleep(200);
            double annualInterest = balance * interestRate / 100.0;
            double monthlyInterest = annualInterest / 12.0;
            log.info("[Thread: {}] Account #{} | Balance: ₹{} | Rate: {}% | Annual Interest: ₹{} | Monthly: ₹{}",
                    getName(), accountNo, balance, interestRate,
                    Math.round(annualInterest * 100.0) / 100.0,
                    Math.round(monthlyInterest * 100.0) / 100.0);
        } catch (InterruptedException e) {
            log.error("[Thread: {}] Interrupted: {}", getName(), e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}
