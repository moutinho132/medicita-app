package com.medicita.infrastructure.web;

import com.medicita.domain.Registro;
import com.medicita.domain.Registro.Datos;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RegistroMapper {
    Datos toDatos(RegistroRequest request);

    @Mapping(target = ".", source = "datos")
    RegistroResponse toResponse(Registro registro);
}
