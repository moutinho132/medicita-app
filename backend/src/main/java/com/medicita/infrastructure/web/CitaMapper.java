package com.medicita.infrastructure.web;

import com.medicita.application.port.in.AgendarCita.Comando;
import com.medicita.domain.Cita;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CitaMapper {
    Comando toComando(AgendarCitaRequest request);
    CitaResponse toResponse(Cita cita);
}