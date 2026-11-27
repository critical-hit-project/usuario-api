package com.critical_hit.usuario.repository;

import com.critical_hit.usuario.model.JogoAdquirido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface JogoAdquiridoRepository extends JpaRepository<JogoAdquirido, Long> {

    List<JogoAdquirido> findByUsuarioId(Long usuarioId);

    List<JogoAdquirido> findByUsuarioIdAndJogoIdIn(Long usuarioId, Collection<Long> jogoIds);
}
