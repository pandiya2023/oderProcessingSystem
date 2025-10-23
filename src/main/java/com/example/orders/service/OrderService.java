package com.example.orders.service;

import com.example.orders.model.*;
import com.example.orders.utility.GenerateId;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Log4j2
public class OrderService {

    private final Map<String, Order> repo = new ConcurrentHashMap<>();
@Autowired
    private GenerateId generateId;

    public Order createOrder(OrderCreateRequest req) {

        String id = generateId.nextId();
        log.info("Generated Sequence ID :: {}",id);
       Order order =  Order.builder()
                .id(id)
                .customerId(req.getCustomerId())
                .items(req.getItems())
                .status(OrderStatus.PENDING)
                .createdAt(Instant.now())
                .build();

        repo.put(id, order);
        log.info("Order Has been Created Successfully :: {}",id);
        return order;
    }

    public Optional<Order> getOrder(String id) {
        return Optional.ofNullable(repo.get(id));
    }

    public List<Order> listOrders(OrderStatus status) {
        return repo.values().stream()
                .filter(o -> status == null || o.getStatus() == status)
                .sorted(Comparator.comparing(Order::getCreatedAt))
                .collect(Collectors.toList());
    }

    public Optional<Order> updateStatus(String id, OrderStatus status) {
        Order o = repo.get(id);
        if (o == null) return Optional.empty();
        o.setStatus(status);
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
            o.setUpdatedAt(Instant.now());
        }
        return Optional.of(o);
    }

    public boolean cancelOrder(String id) {
        Order o = repo.get(id);
        if (o == null) return false;
        if (o.getStatus() != OrderStatus.PENDING) {
            log.info("Order Has not been cancelled due to OrderStatus :: {} for Order Id :: {}",o.getStatus(),id);
            return false;
        }

        o.setStatus(OrderStatus.CANCELLED);
        o.setUpdatedAt(Instant.now());
        log.info("Order Has been cancelled successfully :: {}",id);
        return true;
    }

    // Background job: every 5 minutes, transition PENDING -> PROCESSING
    @Scheduled(fixedRateString = "PT5M") // ISO-8601 duration: 5 minutes
    public void movePendingToProcessing() {
        log.info("Schedule has been executed ::");
        for (Order o : repo.values()) {
            if (o.getStatus() == OrderStatus.PENDING) {
                o.setStatus(OrderStatus.PROCESSING);
                o.setUpdatedAt(Instant.now());
            }
        }
    }
}
