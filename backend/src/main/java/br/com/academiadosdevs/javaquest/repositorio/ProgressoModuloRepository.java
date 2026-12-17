package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.ProgressoModulo;
import br.com.academiadosdevs.javaquest.dominio.ProgressoModuloId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgressoModuloRepository extends JpaRepository<ProgressoModulo, ProgressoModuloId> {

    List<ProgressoModulo> findByUsuarioId(Long usuarioId);

    Optional<ProgressoModulo> findByUsuarioIdAndModuloCodigo(Long usuarioId, String moduloCodigo);
}
