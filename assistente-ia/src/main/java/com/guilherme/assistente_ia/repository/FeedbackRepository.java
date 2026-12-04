package com.guilherme.assistente_ia.repository;

import com.guilherme.assistente_ia.model.FeedbackRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<FeedbackRegistro, Long> {
}