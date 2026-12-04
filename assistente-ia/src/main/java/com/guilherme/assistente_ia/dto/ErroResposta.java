package com.guilherme.assistente_ia.dto;

import java.util.List;

public record ErroResposta(String mensagem, List<String> detalhes){
}
