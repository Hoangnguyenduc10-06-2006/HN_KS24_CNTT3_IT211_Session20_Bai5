package com.re.session20.service.impl;

import com.re.session20.model.client.QrGeneratorClient;
import com.re.session20.model.dto.request.CheckoutRequest;
import com.re.session20.model.dto.request.QrRequest;
import com.re.session20.model.dto.response.QrResponse;
import com.re.session20.model.entity.*;
import com.re.session20.repository.BookingOrderRepository;
import com.re.session20.repository.FanAccountRepository;
import com.re.session20.repository.TicketCategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketServiceImpl implements TicketService {

    private final TicketCategoryRepository ticketCategoryRepository;
    private final FanAccountRepository fanAccountRepository;
    private final BookingOrderRepository bookingOrderRepository;
    private final QrGeneratorClient qrGeneratorClient;

    @Override
    public Map<String, List<com.re.session20.dto.TicketCategoryDto>> getAvailableTicketsGroupedByConcert() {
        return ticketCategoryRepository.findAll().stream()
                .filter(cat -> cat.getRemainingQuantity() > 0)
                .collect(Collectors.groupingBy(
                        cat -> cat.getConcert().getName(),
                        Collectors.mapping(cat -> com.re.session20.dto.TicketCategoryDto.builder()
                                .id(cat.getId())
                                .name(cat.getName())
                                .price(cat.getPrice())
                                .remainingQuantity(cat.getRemainingQuantity())
                                .build(), Collectors.toList())
                ));
    }

    @Override
    @Transactional
    public BookingOrder checkout(CheckoutRequest request, String fanEmail) {
        FanAccount fan = fanAccountRepository.findByEmail(fanEmail)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin tài khoản Fan"));


        BookingOrder order = BookingOrder.builder()
                .fan(fan)
                .status(OrderStatus.FAILED)
                .build();


        List<BookingItem> items = request.getItems().stream().map(itemDto -> {
            TicketCategory category = ticketCategoryRepository.findById(itemDto.getTicketCategoryId())
                    .orElseThrow(() -> new RuntimeException("Hạng vé không tồn tại"));

            if (category.getRemainingQuantity() < itemDto.getQuantity()) {
                throw new RuntimeException("Hạng vé " + category.getName() + " đã hết hoặc không đủ số lượng bán");
            }


            category.setRemainingQuantity(category.getRemainingQuantity() - itemDto.getQuantity());
            ticketCategoryRepository.save(category);

            return BookingItem.builder()
                    .bookingOrder(order)
                    .ticketCategory(category)
                    .quantity(itemDto.getQuantity())
                    .subTotal(category.getPrice() * itemDto.getQuantity())
                    .build();
        }).collect(Collectors.toList());


        double totalAmount = items.stream().mapToDouble(BookingItem::getSubTotal).sum();
        order.setBookingItems(items);
        order.setTotalAmount(totalAmount);


        BookingOrder savedOrder = bookingOrderRepository.save(order);


        try {
            QrRequest qrRequest = new QrRequest(savedOrder.getId(), fan.getEmail());
            QrResponse qrResponse = qrGeneratorClient.generateQrCode(qrRequest);

            savedOrder.setQrCodeUrl(qrResponse.getQrUrl());
            savedOrder.setStatus(OrderStatus.SUCCESS);
        } catch (Exception e) {
            log.error("Hệ thống tạo mã QR của đối tác gặp sự cố hoặc Timeout. Chuyển trạng thái chờ xử lý: {}", e.getMessage());
            savedOrder.setQrCodeUrl(null);
            savedOrder.setStatus(OrderStatus.PENDING_QR);
        }

        return bookingOrderRepository.save(savedOrder);
    }
}