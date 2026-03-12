package com.reto.reactivo.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${ms.capacidad.url:http://localhost:8081}")
    private String capacidadBaseUrl;

    @Value("${ms.reporte.url:http://localhost:8083}")
    private String reporteBaseUrl;

    @Bean
    public WebClient capacidadWebClient() {
        return WebClient.builder()
                .baseUrl(capacidadBaseUrl)
                .build();
    }

    @Bean
    public WebClient reporteWebClient() {
        return WebClient.builder()
                .baseUrl(reporteBaseUrl)
                .build();
    }
}
