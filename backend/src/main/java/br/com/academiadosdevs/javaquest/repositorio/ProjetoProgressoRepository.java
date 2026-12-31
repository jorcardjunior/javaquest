package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.ProjetoProgresso;
import br.com.academiadosdevs.javaquest.dominio.ProjetoProgressoId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjetoProgressoRepository extends JpaRepository<ProjetoProgresso, ProjetoProgressoId> {

    List<ProjetoProgresso> findByUsuarioId(Long usuarioId);

    Optional<ProjetoProgresso> findByUsuarioIdAndProjetoCodigo(Long usuarioId, String projetoCodigo);
}
