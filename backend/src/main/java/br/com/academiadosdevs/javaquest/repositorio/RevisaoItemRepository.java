package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.RevisaoItem;
import br.com.academiadosdevs.javaquest.dominio.RevisaoItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RevisaoItemRepository extends JpaRepository<RevisaoItem, RevisaoItemId> {

    List<RevisaoItem> findByUsuarioIdAndProximaRevisaoLessThanEqualOrderByProximaRevisao(
            Long usuarioId, LocalDate data);

    List<RevisaoItem> findByUsuarioIdOrderByProximaRevisao(Long usuarioId);

    Optional<RevisaoItem> findByUsuarioIdAndExercicioCodigo(Long usuarioId, String exercicioCodigo);
}
