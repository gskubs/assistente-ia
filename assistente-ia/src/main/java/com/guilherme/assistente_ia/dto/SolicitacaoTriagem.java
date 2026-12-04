package com.guilherme.assistente_ia.dto;

import jakarta.validation.constraints.NotBlank;

public record SolicitacaoTriagem (@NotBlank String solicitante, @NotBlank String descricaoProblema){
}
