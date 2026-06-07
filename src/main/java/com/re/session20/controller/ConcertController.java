package com.re.session20.controller;

import com.re.session20.model.dto.request.CheckoutRequest;
import com.re.session20.model.entity.BookingOrder;
import com.re.session20.service.impl.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/concert")
@RequiredArgsConstructor
public class ConcertController {

    private final TicketService ticketService;

    @GetMapping("/tickets/available")
    public ResponseEntity<Map<String, List<com.re.session20.dto.TicketCategoryDto>>> getAvailableTickets() {
        return ResponseEntity.ok(ticketService.getAvailableTicketsGroupedByConcert());
    }

    @PostMapping("/bookings/checkout")
    public ResponseEntity<BookingOrder> checkout(@RequestBody CheckoutRequest request,
                                                 @AuthenticationPrincipal UserDetails userDetails) {
        BookingOrder order = ticketService.checkout(request, userDetails.getUsername());
        return ResponseEntity.ok(order);
    }
}