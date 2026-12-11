package dev.mercadolab.store.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Data;

@Data
@Configuration
@ConfigurationProperties(prefix = "mail")
public class MailConfig {
    private String from;
    private String senderName;
}

