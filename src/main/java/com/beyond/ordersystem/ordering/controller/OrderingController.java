package com.beyond.ordersystem.ordering.controller;

import com.beyond.ordersystem.ordering.dto.OrderItemCreateDto;
import com.beyond.ordersystem.ordering.dto.OrderingListDto;
import com.beyond.ordersystem.ordering.service.OrderingService;
import com.beyond.ordersystem.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ordering")
public class OrderingController {

    private final OrderingService orderingService;

    public OrderingController(OrderingService orderingService) {
        this.orderingService = orderingService;
    }

    // POST 주문생성 - USER
    @PostMapping("/create")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> create(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestBody @Valid List<OrderItemCreateDto> items
    ) {
        orderingService.createOrder(principal.getUsername(), items);
        return ResponseEntity.status(HttpStatus.CREATED).body("OK");
    }

    // GET 주문목록 - ADMIN
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> list() {
        List<OrderingListDto> list = orderingService.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(list);
    }

    // GET 내 주문목록 - USER
    @GetMapping("/myorders")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> myorders(@AuthenticationPrincipal CustomUserDetails principal) {
        List<OrderingListDto> list = orderingService.findMyOrders(principal.getUsername());
        return ResponseEntity.status(HttpStatus.OK).body(list);
    }
}
