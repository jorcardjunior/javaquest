package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.UsuarioConquista;
import br.com.academiadosdevs.javaquest.dominio.UsuarioConquistaId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioConquistaRepository extends JpaRepository<UsuarioConquista, UsuarioConquistaId> {

    List<UsuarioConquista> findByUsuarioIdOrderByObtidaEmDesc(Long usuarioId);

    boolean existsByUsuarioIdAndConquistaCodigo(Long usuarioId, String conquistaCodigo);
}
