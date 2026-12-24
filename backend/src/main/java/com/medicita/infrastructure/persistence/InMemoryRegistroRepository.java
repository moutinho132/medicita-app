package com.medicita.infrastructure.persistence;

import com.medicita.application.port.out.RegistroRepository;
import com.medicita.domain.ConflictoRegistroException;
import com.medicita.domain.Registro;
import com.medicita.domain.TipoRegistro;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("!h2")
public class InMemoryRegistroRepository implements RegistroRepository {
    private final Map<UUID, Registro> registros = new HashMap<>();
    private final Map<ClaveAlta, Registro> altas = new HashMap<>();

    @Override
    public synchronized Registro guardarAlta(String clave, Registro registro) {
        ClaveAlta claveAlta = new ClaveAlta(registro.tipo(), clave);
        return altas.computeIfAbsent(claveAlta, ignorada -> {
            guardar(registro);
            return registro;
        });
    }

    @Override
    public synchronized List<Registro> listar(TipoRegistro tipo) {
        return registros.values().stream().filter(registro -> registro.tipo() == tipo).toList();
    }

    @Override
    public synchronized Optional<Registro> buscar(TipoRegistro tipo, UUID id) {
        return Optional.ofNullable(registros.get(id)).filter(registro -> registro.tipo() == tipo);
    }

    @Override
    public synchronized boolean actualizar(Registro registro) {
        if (buscar(registro.tipo(), registro.id()).isEmpty()) {
            return false;
        }
        guardar(registro);
        return true;
    }

    @Override
    public synchronized void eliminar(TipoRegistro tipo, UUID id) {
        if (buscar(tipo, id).isPresent()) {
            registros.remove(id);
        }
    }

    private void guardar(Registro registro) {
        boolean ocupado = registros.values().stream().anyMatch(actual -> actual.tipo() == registro.tipo()
                && !actual.id().equals(registro.id()) && actual.datos().correo().equals(registro.datos().correo()));
        if (ocupado) {
            throw ConflictoRegistroException.correoOcupado();
        }
        registros.put(registro.id(), registro);
    }

    private record ClaveAlta(TipoRegistro tipo, String clave) { }
}
