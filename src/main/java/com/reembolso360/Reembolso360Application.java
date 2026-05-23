package com.reembolso360;

import com.reembolso360.config.UploadProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
@EnableConfigurationProperties(UploadProperties.class)
public class Reembolso360Application {

    public static void main(String[] args) {
        SpringApplication.run(Reembolso360Application.class, args);
    }
}
