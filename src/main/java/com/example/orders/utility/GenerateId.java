package com.example.orders.utility;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class GenerateId {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final AtomicLong sequence = new AtomicLong(0);

    public synchronized String nextId() {
        long nowMillis = System.currentTimeMillis();
        long seq = sequence.getAndIncrement(); // always increments, never resets

        // Use current time in seconds for timestamp formatting
        LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), ZoneId.systemDefault());
        String timestamp = dateTime.format(formatter);

        return String.format("ORD-%s-%d", timestamp, seq);
    }
}
