package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.Exercicio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExercicioRepository extends JpaRepository<Exercicio, String> {

    List<Exercicio> findByModuloCodigoAndAtivoTrueOrderByOrdem(String moduloCodigo);

    List<Exercicio> findByModuloCodigoAndBossTrueAndAtivoTrueOrderByOrdem(String moduloCodigo);

    List<Exercicio> findByModuloCodigoAndBossFalseAndAtivoTrueOrderByOrdem(String moduloCodigo);

    long countByModuloCodigoAndBossFalseAndAtivoTrue(String moduloCodigo);
}
