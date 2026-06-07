package com.re.session20.dto;

import lombok.*;

@Getter @Setter @AllArgsConstructor @Builder
public class TicketCategoryDto { private Long id; private String name; private double price; private int remainingQuantity; }