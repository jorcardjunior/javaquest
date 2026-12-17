package br.com.academiadosdevs.javaquest.repositorio;

import br.com.academiadosdevs.javaquest.dominio.Nivel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NivelRepository extends JpaRepository<Nivel, String> {

    List<Nivel> findAllByOrderByOrdem();
}
