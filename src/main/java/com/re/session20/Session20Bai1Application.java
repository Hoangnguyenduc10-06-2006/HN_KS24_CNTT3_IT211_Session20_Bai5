package com.re.session20;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.re.session20")
public class Session20Bai1Application {

    public static void main(String[] args) {
        SpringApplication.run(Session20Bai1Application.class, args);
    }

}
