package org.example.infrastructure.numbergenerator.http;


import lombok.Builder;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "eurojackpot.number-generator.http.client.config")
@Builder
public record RandomNumberGeneratorRestTemplateConfigurationProperties(long connectionTimeout, long readTimeout, String uri, int port) {
}
