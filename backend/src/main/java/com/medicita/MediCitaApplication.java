package com.medicita;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class MediCitaApplication {
    public static void main(String[] args) {
        SpringApplication.run(MediCitaApplication.class, args);
    }
}