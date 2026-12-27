package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.Tentativa;
import br.com.academiadosdevs.javaquest.dominio.TipoExercicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface TentativaRepository extends JpaRepository<Tentativa, Long> {

    List<Tentativa> findByUsuarioIdAndExercicioCodigoOrderByCriadoEmDesc(Long usuarioId, String exercicioCodigo);

    /** Cronológica (criado_em, com id como desempate) para o alvo adaptativo. */
    List<Tentativa> findByUsuarioIdOrderByCriadoEmAscIdAsc(Long usuarioId);

    long countByUsuarioId(Long usuarioId);

    long countByUsuarioIdAndCorretoTrue(Long usuarioId);

    long countByUsuarioIdAndCriadoEmAfter(Long usuarioId, OffsetDateTime depois);

    long countByUsuarioIdAndCorretoTrueAndExercicioTipo(Long usuarioId, TipoExercicio tipo);

    /** Exercícios diferentes com ao menos 1 resposta (conquistas CEM_EXERCICIOS, QUINHENTOS). */
    @Query("select count(distinct t.exercicio.codigo) from Tentativa t where t.usuario.id = :usuarioId")
    long contarExerciciosDiferentes(@Param("usuarioId") Long usuarioId);

    /** Módulos com ao menos 1 resposta do usuário (cartões novos do dia, doc 03 9.5). */
    @Query("select distinct t.exercicio.modulo.codigo from Tentativa t where t.usuario.id = :usuarioId")
    List<String> modulosComRespostaDoUsuario(@Param("usuarioId") Long usuarioId);

    /** Respostas a partir de um instante (inclusivo) — resumo semanal, doc 03 9.5. */
    List<Tentativa> findByUsuarioIdAndCriadoEmGreaterThanEqualOrderByCriadoEmAscIdAsc(
            Long usuarioId, OffsetDateTime de);
}
