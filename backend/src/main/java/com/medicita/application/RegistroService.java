package com.medicita.application;

import com.medicita.application.port.in.GestionarRegistros;
import com.medicita.application.port.out.RegistroRepository;
import com.medicita.domain.ConflictoRegistroException;
import com.medicita.domain.Registro;
import com.medicita.domain.Registro.Datos;
import com.medicita.domain.RegistroNoEncontradoException;
import com.medicita.domain.TipoRegistro;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public class RegistroService implements GestionarRegistros {
    private static final Pattern CLAVE_VALIDA = Pattern.compile("[A-Za-z0-9._:-]{1,255}");
    private final RegistroRepository repository;

    public RegistroService(RegistroRepository repository) {
        this.repository = repository;
    }

    @Override
    public Registro crear(TipoRegistro tipo, String clave, Datos datos) {
        if (clave == null || !CLAVE_VALIDA.matcher(clave).matches()) {
            throw new IllegalArgumentException("Idempotency-Key debe tener de 1 a 255 caracteres ASCII: letras, numeros, . _ : -");
        }
        Registro original = repository.guardarAlta(clave, new Registro(UUID.randomUUID(), tipo, datos));
        if (!original.datos().equals(datos)) {
            throw ConflictoRegistroException.claveReutilizada();
        }
        return original;
    }

    @Override
    public List<Registro> listar(TipoRegistro tipo) {
        return repository.listar(tipo);
    }

    @Override
    public Registro buscar(TipoRegistro tipo, UUID id) {
        return repository.buscar(tipo, id).orElseThrow(() -> new RegistroNoEncontradoException(id));
    }

    @Override
    public Registro actualizar(TipoRegistro tipo, UUID id, Datos datos) {
        Registro registro = new Registro(id, tipo, datos);
        if (!repository.actualizar(registro)) {
            throw new RegistroNoEncontradoException(id);
        }
        return registro;
    }

    @Override
    public void eliminar(TipoRegistro tipo, UUID id) {
        repository.eliminar(tipo, id);
    }
}
