package com.medicita.infrastructure.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record AgendarCitaRequest(@NotBlank @Size(max = 255) String doctorId,
                                 @NotBlank @Size(max = 255) String pacienteId,
                                 @NotNull LocalDateTime fechaHora) { }