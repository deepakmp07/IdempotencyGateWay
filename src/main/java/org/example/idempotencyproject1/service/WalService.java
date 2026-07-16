package org.example.idempotencyproject1.service;

import lombok.AllArgsConstructor;
import lombok.Generated;
import org.example.idempotencyproject1.entities.WalEntry;
import org.example.idempotencyproject1.enums.WalStatus;
import org.example.idempotencyproject1.repository.WalEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class WalService {
    private final WalEntryRepository walEntryRepository;

    @Transactional
    public void createLog(String key, String payload) {
        WalEntry entry = WalEntry.builder().idempotencyKey(key).operation("PAYMENT").payload(payload).status(WalStatus.STARTED).build();
        this.walEntryRepository.save(entry);
    }

    @Transactional
    public void markCompleted(String key) {
        WalEntry entry = (WalEntry)this.walEntryRepository.findByIdempotencyKey(key).orElseThrow();
        entry.setStatus(WalStatus.COMPLETED);
    }

    @Transactional
    public void markFailed(String key) {
        WalEntry entry = (WalEntry)this.walEntryRepository.findByIdempotencyKey(key).orElseThrow();
        entry.setStatus(WalStatus.COMPLETED);
    }
}
