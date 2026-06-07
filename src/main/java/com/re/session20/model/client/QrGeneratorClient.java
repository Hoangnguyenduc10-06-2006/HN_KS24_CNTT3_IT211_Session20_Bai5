package com.re.session20.model.client;

import com.re.session20.model.dto.request.QrRequest;
import com.re.session20.model.dto.response.QrResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Configuration
@FeignClient(name = "qrGeneratorClient", url = "${app.client.qr-url:https://66509f40ec9b4a4a6032d164.mockapi.io/api/v1}")
public interface QrGeneratorClient {
    @PostMapping("/qr-generate")
    QrResponse generateQrCode(@RequestBody QrRequest request);
}
