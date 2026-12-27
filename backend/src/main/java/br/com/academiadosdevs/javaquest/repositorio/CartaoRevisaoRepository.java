package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.CartaoRevisao;
import br.com.academiadosdevs.javaquest.dominio.CartaoRevisaoId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CartaoRevisaoRepository extends JpaRepository<CartaoRevisao, CartaoRevisaoId> {

    List<CartaoRevisao> findByUsuarioIdAndProximaRevisaoLessThanEqualOrderByProximaRevisao(
            Long usuarioId, LocalDate data);

    List<CartaoRevisao> findByUsuarioIdOrderByProximaRevisao(Long usuarioId);

    Optional<CartaoRevisao> findByUsuarioIdAndCartaoCodigo(Long usuarioId, String cartaoCodigo);
}
