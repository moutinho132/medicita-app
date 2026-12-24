package com.medicita.application.port.out;

import com.medicita.domain.Registro;
import com.medicita.domain.TipoRegistro;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistroRepository {
    // Guarda el alta y su resultado juntos, o devuelve el resultado original para la clave.
    Registro guardarAlta(String clave, Registro registro);
    List<Registro> listar(TipoRegistro tipo);
    Optional<Registro> buscar(TipoRegistro tipo, UUID id);
    boolean actualizar(Registro registro);
    void eliminar(TipoRegistro tipo, UUID id);
}
