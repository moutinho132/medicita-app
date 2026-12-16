package com.medicita.infrastructure.config;

import com.medicita.application.CitaService;
import com.medicita.application.port.out.CitaRepository;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    CitaService citaService(CitaRepository repository, Clock clock) {
        return new CitaService(repository, clock);
    }
}