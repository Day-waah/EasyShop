package com.smartcart.checkout.controller;

import com.smartcart.checkout.dto.OrderDto;
import com.smartcart.checkout.dto.OrderPlacementRequest;
import com.smartcart.checkout.model.User;
import com.smartcart.checkout.service.OrderService;
import com.smartcart.checkout.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<OrderDto> placeOrder(@Valid @RequestBody OrderPlacementRequest request) {
        User user = userService.getCurrentUser();
        OrderDto order = orderService.placeOrder(user, request);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<OrderDto>> getOrderHistory() {
        User user = userService.getCurrentUser();
        List<OrderDto> history = orderService.getOrderHistoryForUser(user);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable UUID id) {
        User user = userService.getCurrentUser();
        OrderDto order = orderService.getOrderById(id, user);
        return ResponseEntity.ok(order);
    }
}
