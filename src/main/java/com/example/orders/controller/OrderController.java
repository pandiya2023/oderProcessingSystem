package com.example.orders.controller;

import com.example.orders.model.Order;
import com.example.orders.model.OrderCreateRequest;
import com.example.orders.model.OrderStatus;
import com.example.orders.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private  OrderService orderService;

/*    public OrderController(OrderService orderService) {

        this.orderService = orderService;
    }*/

    @PostMapping("/create")
    public ResponseEntity<Order> createOrder(@RequestBody OrderCreateRequest req) {
        Order created = orderService.createOrder(req);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable String id) {
        Optional<Order> o = orderService.getOrder(id);
        return o.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping()
    public ResponseEntity<List<Order>> listOrders(@RequestParam(required = false) OrderStatus status) {
        List<Order> list = orderService.listOrders(status);
        return ResponseEntity.ok(list);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(@PathVariable String id, @RequestParam OrderStatus status) {
        Optional<Order> o = orderService.updateStatus(id, status);
        return o.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<String> cancelOrder(@PathVariable String id) {
        boolean ok = orderService.cancelOrder(id);
        if (ok) return ResponseEntity.ok("Order canceled");
        return ResponseEntity.badRequest().body("Order cannot be canceled (only PENDING can be canceled)");
    }
}
