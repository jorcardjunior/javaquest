package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.ConfigIa;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Configuracao de IA por usuario (aba Tutor — doc 05, secao 4.4). A PK e o
 * proprio {@code usuario_id}, entao {@code findById} ja e "a configuracao
 * desta pessoa".
 */
public interface ConfigIaRepository extends JpaRepository<ConfigIa, Long> {
}
