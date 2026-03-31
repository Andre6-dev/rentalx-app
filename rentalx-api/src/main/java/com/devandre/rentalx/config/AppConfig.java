package com.devandre.rentalx.config;

import com.devandre.rentalx.ApplicationProperties;
import com.devandre.rentalx.location.ConsoleLoggingEmailService;
import com.devandre.rentalx.location.EmailService;
import com.devandre.rentalx.location.JavaMailService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;

public class AppConfig {

    @Bean
    @ConditionalOnProperty(name = "rentalx.email-service-type", havingValue = "console")
    EmailService consoleLoggingEmailService(ApplicationProperties props) {
        return new ConsoleLoggingEmailService(props);
    }

    @Bean
    @ConditionalOnProperty(name = "rentalx.email-service-type", havingValue = "javamail", matchIfMissing = true)
    EmailService javaMailService(JavaMailSender javaMailSender, ApplicationProperties props) {
        return new JavaMailService(javaMailSender, props);
    }
}
