package com.medicita.application.port.in;

import com.medicita.domain.Registro;
import com.medicita.domain.Registro.Datos;
import com.medicita.domain.TipoRegistro;
import java.util.List;
import java.util.UUID;

public interface GestionarRegistros {
    Registro crear(TipoRegistro tipo, String clave, Datos datos);
    List<Registro> listar(TipoRegistro tipo);
    Registro buscar(TipoRegistro tipo, UUID id);
    Registro actualizar(TipoRegistro tipo, UUID id, Datos datos);
    void eliminar(TipoRegistro tipo, UUID id);
}
