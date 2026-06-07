package com.re.session20.service.impl;

import com.re.session20.model.dto.request.CheckoutRequest;
import com.re.session20.model.entity.BookingOrder;

import java.util.List;
import java.util.Map;

public interface TicketService {
    Map<String, List<com.re.session20.dto.TicketCategoryDto>> getAvailableTicketsGroupedByConcert();
    BookingOrder checkout(CheckoutRequest request, String fanEmail);
}