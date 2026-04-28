package com.banking.thread;

import lombok.extern.slf4j.Slf4j;

/**
 * TransactionProcessorRunnable implements Runnable (Review 1 concept: multithreading).
 * Demonstrates the Runnable interface approach to threading.
 * Used to simulate async notification dispatch after a transaction completes.
 *
 * Concept: Multithreading via implementing Runnable interface
 */
@Slf4j
public class TransactionProcessorRunnable implements Runnable {

    private final String transactionType;
    private final Long accountNo;
    private final Double amount;
    private final String userEmail;

    public TransactionProcessorRunnable(String transactionType, Long accountNo,
                                         Double amount, String userEmail) {
        this.transactionType = transactionType;
        this.accountNo = accountNo;
        this.amount = amount;
        this.userEmail = userEmail;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        log.info("[Runnable: {}] Processing {} notification for Account #{}", threadName, transactionType, accountNo);
        try {
            // Simulate sending email / SMS notification
            Thread.sleep(300);
            log.info("[Runnable: {}] Notification sent to {} | {} ₹{} on Account #{}",
                    threadName, userEmail, transactionType, amount, accountNo);
        } catch (InterruptedException e) {
            log.error("[Runnable: {}] Interrupted: {}", threadName, e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}
