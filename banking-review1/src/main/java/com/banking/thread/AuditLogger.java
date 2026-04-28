package com.banking.thread;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AuditLogger uses a single-thread ExecutorService (background thread)
 * to write audit entries asynchronously — so banking operations are
 * never slowed down by logging I/O.
 *
 * Concept: Multithreading via ExecutorService (Thread Pool)
 */
@Component
@Slf4j
public class AuditLogger {

    // Single background thread dedicated to audit logging
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "AuditLogThread");
        t.setDaemon(true); // won't block JVM shutdown
        return t;
    });

    /**
     * Logs an audit event asynchronously on a background thread.
     *
     * @param event   e.g. "DEPOSIT", "LOAN_APPROVED"
     * @param details human-readable detail string
     */
    public void log(String event, String details) {
        executor.submit(() -> {
            // Simulate I/O delay (e.g. writing to file / external system)
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
            log.info("[AUDIT] [{}] {} | {}", LocalDateTime.now(), event, details);
        });
    }
}
