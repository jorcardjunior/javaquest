package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TentativaRepository extends JpaRepository<Tentativa, Long> {

    List<Tentativa> findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(Long usuarioId, String exercicioCodigo);

    long countByUsuarioId(Long usuarioId);
}
