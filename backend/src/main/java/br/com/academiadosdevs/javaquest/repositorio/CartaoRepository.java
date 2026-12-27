package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.Cartao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartaoRepository extends JpaRepository<Cartao, String> {

    List<Cartao> findByModuloCodigoAndAtivoTrueOrderByOrdem(String moduloCodigo);
}
