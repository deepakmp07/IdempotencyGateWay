package org.example.idempotencyproject1.service;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Generated;
import org.example.idempotencyproject1.dto.IdempotencyResponse;
import org.example.idempotencyproject1.entities.Idempotency;
import org.example.idempotencyproject1.enums.IdempotencyStatus;
import org.example.idempotencyproject1.exception.*;
import org.example.idempotencyproject1.repository.IdempotencyRepository;
import org.example.idempotencyproject1.util.HashUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class IdempotencyService {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);
    private final IdempotencyRepository idempotencyRepository;
    private final HashUtil hashUtil;

    @Transactional
    public void markCompleted(String idempotencyKey, String payload) {
        Optional<Idempotency> idempotency = this.idempotencyRepository.findByIdempotencyKey(idempotencyKey);
        idempotency.ifPresent((idempotency1) -> {
            idempotency1.setStatus(IdempotencyStatus.COMPLETED);
            idempotency1.setResponseBody(payload);
            this.idempotencyRepository.save(idempotency1);
        });
    }

    @Transactional
    public void markFailed(String idempotencyKey, String payload) {
        Optional<Idempotency> idempotency = this.idempotencyRepository.findByIdempotencyKey(idempotencyKey);
        idempotency.ifPresent((idempotency1) -> {
            idempotency1.setStatus(IdempotencyStatus.FAILED);
            idempotency1.setResponseBody(payload);
            this.idempotencyRepository.save(idempotency1);
        });
    }

    @Transactional
    public IdempotencyResponse checkRequest(String idempotencyKey, String payload) throws ApiException {
        Optional<Idempotency> record = this.idempotencyRepository.findByIdempotencyKey(idempotencyKey);
        String requestHash = this.hashUtil.hash(payload);
        if (record.isPresent()) {
            Idempotency idempotency = (Idempotency)record.get();
            if (!idempotency.getRequestHash().equals(requestHash)) {
                throw new DuplicateKeyException();
            }

            if (idempotency.getStatus() == IdempotencyStatus.COMPLETED) {
                throw new AlreadyProcessedException();
            }

            if (idempotency.getStatus() == IdempotencyStatus.IN_PROGRESS) {
                throw new InProgressException();
            }

            if (idempotency.getStatus() == IdempotencyStatus.FAILED) {
                throw new RequestFailedException();
            }
        }

        try {
            Idempotency idempotency = Idempotency.builder().idempotencyKey(idempotencyKey).status(IdempotencyStatus.IN_PROGRESS).requestHash(requestHash).build();
            this.idempotencyRepository.saveAndFlush(idempotency);
        } catch (Exception var7) {
            Optional<Idempotency> idempotency = this.idempotencyRepository.findByIdempotencyKey(idempotencyKey);
            if (((Idempotency)idempotency.get()).getStatus() == IdempotencyStatus.COMPLETED) {
                throw new AlreadyProcessedException();
            }

            throw new InProgressException();
        }

        return new IdempotencyResponse(HttpStatus.CREATED, (String)null);
    }

}
