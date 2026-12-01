package com.guilherme.assistente_ia;

import jakarta.validation.constraints.NotBlank;

public record DadosFeedback(@NotBlank String cliente, @NotBlank String comentario) {
}
