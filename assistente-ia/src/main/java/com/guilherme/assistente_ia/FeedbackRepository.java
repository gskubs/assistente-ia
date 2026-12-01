package com.guilherme.assistente_ia;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<FeedbackRegistro, Long> {
}