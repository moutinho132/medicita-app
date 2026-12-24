package com.medicita.infrastructure.persistence;

import com.medicita.application.port.out.RegistroRepository;
import com.medicita.domain.ConflictoRegistroException;
import com.medicita.domain.Registro;
import com.medicita.domain.Registro.Datos;
import com.medicita.domain.TipoRegistro;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
@Profile("h2")
public class H2RegistroRepository implements RegistroRepository {
    private static final RowMapper<Registro> MAPPER = (result, row) -> new Registro(
            result.getObject("id", UUID.class), TipoRegistro.valueOf(result.getString("tipo")),
            new Datos(result.getString("nombre_completo"), result.getString("correo"), result.getString("especialidad")));
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public H2RegistroRepository(JdbcTemplate jdbc, PlatformTransactionManager transactionManager) {
        this.jdbc = jdbc;
        this.transaction = new TransactionTemplate(transactionManager);
    }

    @Override
    public Registro guardarAlta(String clave, Registro registro) {
        return buscarAlta(registro.tipo(), clave).orElseGet(() -> {
            Datos datos = registro.datos();
            try {
                transaction.executeWithoutResult(status -> {
                    jdbc.update("""
                            INSERT INTO altas_registro (tipo, clave, id, nombre_completo, correo, especialidad)
                            VALUES (?, ?, ?, ?, ?, ?)
                            """, registro.tipo().name(), clave, registro.id(), datos.nombreCompleto(), datos.correo(),
                            datos.especialidad());
                    jdbc.update("""
                            INSERT INTO registros (tipo, id, nombre_completo, correo, especialidad)
                            VALUES (?, ?, ?, ?, ?)
                            """, registro.tipo().name(), registro.id(), datos.nombreCompleto(), datos.correo(),
                            datos.especialidad());
                });
                return registro;
            } catch (DuplicateKeyException exception) {
                return buscarAlta(registro.tipo(), clave).orElseThrow(ConflictoRegistroException::correoOcupado);
            }
        });
    }

    @Override
    public List<Registro> listar(TipoRegistro tipo) {
        return jdbc.query("SELECT * FROM registros WHERE tipo = ?", MAPPER, tipo.name());
    }

    @Override
    public Optional<Registro> buscar(TipoRegistro tipo, UUID id) {
        return jdbc.query("SELECT * FROM registros WHERE tipo = ? AND id = ?", MAPPER, tipo.name(), id)
                .stream().findFirst();
    }

    @Override
    public boolean actualizar(Registro registro) {
        Datos datos = registro.datos();
        try {
            return jdbc.update("""
                    UPDATE registros SET nombre_completo = ?, correo = ?, especialidad = ? WHERE tipo = ? AND id = ?
                    """, datos.nombreCompleto(), datos.correo(), datos.especialidad(), registro.tipo().name(),
                    registro.id()) == 1;
        } catch (DuplicateKeyException exception) {
            throw ConflictoRegistroException.correoOcupado();
        }
    }

    @Override
    public void eliminar(TipoRegistro tipo, UUID id) {
        jdbc.update("DELETE FROM registros WHERE tipo = ? AND id = ?", tipo.name(), id);
    }

    private Optional<Registro> buscarAlta(TipoRegistro tipo, String clave) {
        return jdbc.query("SELECT * FROM altas_registro WHERE tipo = ? AND clave = ?", MAPPER, tipo.name(), clave)
                .stream().findFirst();
    }
}
