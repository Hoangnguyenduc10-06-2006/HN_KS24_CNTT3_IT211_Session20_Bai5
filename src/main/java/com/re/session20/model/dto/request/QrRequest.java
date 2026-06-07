package com.re.session20.model.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class QrRequest {
    private Long orderId;
    private String fanEmail;
}
