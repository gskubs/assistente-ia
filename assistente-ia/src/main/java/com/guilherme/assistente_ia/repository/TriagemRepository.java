package com.guilherme.assistente_ia.repository;

import com.guilherme.assistente_ia.model.TriagemRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TriagemRepository extends JpaRepository<TriagemRegistro, Long> {
}
