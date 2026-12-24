package com.medicita.infrastructure.config;

import com.medicita.application.CitaService;
import com.medicita.application.RegistroService;
import com.medicita.application.port.out.CitaRepository;
import com.medicita.application.port.out.RegistroRepository;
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

    @Bean
    RegistroService registroService(RegistroRepository repository) {
        return new RegistroService(repository);
    }
}