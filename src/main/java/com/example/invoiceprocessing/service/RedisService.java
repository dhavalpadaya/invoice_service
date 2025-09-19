package com.example.invoiceprocessing.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;

@Service
public class RedisService {

    private static final Logger logger = LoggerFactory.getLogger(RedisService.class);

    private static final String invoiceIdPrefix = "INV";
    private static final String INVOICE_ID_REDIS_KEY_PREFIX = "invoice:id:";
    private static final String INVOICE_LOCK_REDIS_KEY_PREFIX = "invoice:lock:";

    private static final Duration LOCK_TTL = Duration.ofMinutes(5);

    private final StringRedisTemplate redisTemplate;

    public RedisService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean acquireLock(String customerId, String invoiceId) {
        String key = INVOICE_LOCK_REDIS_KEY_PREFIX + customerId;
        logger.debug("Attempting to acquire Redis lock for customerId: {}, key: {}, invoiceId: {}", customerId, key, invoiceId);

        boolean acquired = Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, invoiceId, LOCK_TTL));

        if (acquired) {
            logger.info("Lock acquired for customerId: {} with invoiceId: {}", customerId, invoiceId);
        } else {
            logger.warn("Lock already exists for customerId: {}. Invoice generation may be in progress.", customerId);
        }

        return acquired;
    }

    public void releaseLock(String customerId) {
        String key = INVOICE_LOCK_REDIS_KEY_PREFIX + customerId;
        logger.debug("Releasing Redis lock for customerId: {}, key: {}", customerId, key);

        redisTemplate.delete(key);
        logger.info("Lock released for customerId: {}", customerId);
    }

    public String generateInvoiceId() {
        String currentYear = String.valueOf(LocalDate.now().getYear());
        String redisKey = INVOICE_ID_REDIS_KEY_PREFIX + currentYear;

        logger.debug("Generating invoice ID using Redis key: {}", redisKey);

        Long sequence = redisTemplate.opsForValue().increment(redisKey);

        if (sequence == null) {
            logger.error("Failed to increment Redis key: {}. Sequence is null.", redisKey);
            throw new IllegalStateException("Unable to generate invoice ID due to Redis failure");
        }

        String invoiceId = invoiceIdPrefix + "-" + currentYear + "-" + String.format("%04d", sequence);
        logger.info("Generated invoiceId: {} for year: {}", invoiceId, currentYear);

        return invoiceId;
    }
}