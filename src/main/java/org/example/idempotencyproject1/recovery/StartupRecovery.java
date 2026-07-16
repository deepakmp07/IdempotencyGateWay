package org.example.idempotencyproject1.recovery;

import lombok.Generated;
import org.example.idempotencyproject1.service.RecoveryService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class StartupRecovery {
    private final RecoveryService recoveryService;

    @EventListener({ApplicationReadyEvent.class})
    public void recover() {
        this.recoveryService.recover();
    }

    @Generated
    public StartupRecovery(final RecoveryService recoveryService) {
        this.recoveryService = recoveryService;
    }
}
