package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.Modulo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ModuloRepository extends JpaRepository<Modulo, String> {

    List<Modulo> findByNivelCodigoOrderByOrdem(String nivelCodigo);

    /** Todos os módulos na ordem em que aparecem na trilha (nível, depois módulo). */
    @Query("select m from Modulo m join m.nivel n order by n.ordem, m.ordem")
    List<Modulo> findAllNaOrdemDaTrilha();
}
