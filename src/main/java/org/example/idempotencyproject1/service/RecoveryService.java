package org.example.idempotencyproject1.service;

import lombok.AllArgsConstructor;
import lombok.Generated;
import org.example.idempotencyproject1.entities.WalEntry;
import org.example.idempotencyproject1.enums.WalStatus;
import org.example.idempotencyproject1.repository.WalEntryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class RecoveryService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(RecoveryService.class);
    private final WalEntryRepository walRepository;
    private final WalService walService;
    private final IdempotencyService idempotencyService;

    public void recover() {
        log.info("Starting recovery process...");
        List<WalEntry> entries = this.walRepository.findByStatus(WalStatus.STARTED);
        if (entries.isEmpty()) {
            log.info("No pending WAL entries found.");
        } else {
            log.info("Found {} pending WAL entries.", entries.size());

            for (WalEntry entry : entries) {
                log.info("Recovering request. IdempotencyKey={}, Payload={}", entry.getIdempotencyKey(), entry.getPayload());
                this.walService.markFailed(entry.getIdempotencyKey());
                this.idempotencyService.markFailed(entry.getIdempotencyKey(), "\"Recovered after application crash\"");
                log.warn("Marked request as FAILED. IdempotencyKey={}", entry.getIdempotencyKey());
                log.info("Recovery process completed.");
            }

        }
    }
}