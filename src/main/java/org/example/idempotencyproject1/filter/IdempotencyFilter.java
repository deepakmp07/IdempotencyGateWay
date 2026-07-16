package org.example.idempotencyproject1.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Generated;
import org.example.idempotencyproject1.dto.ErrorResponse;
import org.example.idempotencyproject1.enums.FailureType;
import org.example.idempotencyproject1.exception.ApiException;
import org.example.idempotencyproject1.exception.MissingIdempotencyKeyException;
import org.example.idempotencyproject1.exception.UnHandledException;
import org.example.idempotencyproject1.service.FailureClassifierService;
import org.example.idempotencyproject1.service.IdempotencyService;
import org.example.idempotencyproject1.service.WalService;
import org.example.idempotencyproject1.util.JsonUtil;
import org.example.idempotencyproject1.wrapper.CachedBodyHttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Component
public class IdempotencyFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(IdempotencyFilter.class);
    private final IdempotencyService idempotencyService;
    private final WalService walService;
    private final FailureClassifierService failureClassifierService;
    private final JsonUtil jsonUtil;

    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {
        String idempotencyKey = request.getHeader("Idempotency-Key");
        log.info("Incoming request. IdempotencyKey={}", idempotencyKey);
        if (idempotencyKey != null && !idempotencyKey.isEmpty()) {
            log.info("Incoming request. IdempotencyKey={}", idempotencyKey);
            CachedBodyHttpServletRequest cachedBodyHttpServletRequest = new CachedBodyHttpServletRequest(request);
            ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

            try {
                this.idempotencyService.checkRequest(idempotencyKey, cachedBodyHttpServletRequest.getBody());
                log.info("Request accepted. IdempotencyKey={}", idempotencyKey);
                this.walService.createLog(idempotencyKey, cachedBodyHttpServletRequest.getBody());
                chain.doFilter(cachedBodyHttpServletRequest, wrappedResponse);
                String responseBody = new String(wrappedResponse.getContentAsByteArray(), StandardCharsets.UTF_8);
                this.walService.markCompleted(idempotencyKey);
                this.idempotencyService.markCompleted(idempotencyKey, responseBody);
                log.info("Request completed successfully. IdempotencyKey={}", idempotencyKey);
            } catch (Exception e) {
                Throwable actual = e;
                if (e instanceof ServletException) {
                    ServletException servletException = (ServletException)e;
                    if (servletException.getCause() != null) {
                        actual = servletException.getCause();
                    }
                }

                if (actual instanceof ApiException) {
                    ApiException apiException = (ApiException)actual;
                    log.error("Request failed. IdempotencyKey={}, Reason={}", idempotencyKey, e.getMessage());
                    ErrorResponse error = new ErrorResponse(LocalDateTime.now(), apiException.getStatus().value(), apiException.getStatus().getReasonPhrase(), apiException.getMessage(), request.getRequestURI());
                    response.setStatus(apiException.getStatus().value());
                    response.getWriter().write(this.jsonUtil.toJson(error));
                } else if (actual instanceof UnHandledException) {
                    UnHandledException unhandledException = (UnHandledException)actual;
                    log.error("Request failed. IdempotencyKey={}, Reason={}", idempotencyKey, e.getMessage());
                    FailureType type = this.failureClassifierService.classify(e);
                    switch (type) {
                        case LOGIC_BUG:
                        case BUSINESS_FAILURE:
                            this.idempotencyService.markFailed(idempotencyKey, e.getMessage());
                            this.walService.markFailed(idempotencyKey);
                        case TRANSIENT:
                        default:
                            ErrorResponse error = new ErrorResponse(LocalDateTime.now(), unhandledException.getStatus().value(), unhandledException.getStatus().getReasonPhrase(), unhandledException.getMessage(), request.getRequestURI());
                            response.setStatus(unhandledException.getStatus().value());
                            response.getWriter().write(this.jsonUtil.toJson(error));
                    }
                }
            } finally {
                response.setContentType("application/json");
                wrappedResponse.copyBodyToResponse();
            }

        } else {
            response.setStatus(400);
            log.error("Missing Idempotency-Key");
            throw new MissingIdempotencyKeyException();
        }
    }

    @Generated
    public IdempotencyFilter(final IdempotencyService idempotencyService, final WalService walService, final FailureClassifierService failureClassifierService, final JsonUtil jsonUtil) {
        this.idempotencyService = idempotencyService;
        this.walService = walService;
        this.failureClassifierService = failureClassifierService;
        this.jsonUtil = jsonUtil;
    }
}

