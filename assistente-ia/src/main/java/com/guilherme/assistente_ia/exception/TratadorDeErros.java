package com.guilherme.assistente_ia.exception;

import com.guilherme.assistente_ia.dto.ErroResposta;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class TratadorDeErros {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErroResposta tratarValidacao(MethodArgumentNotValidException ex) {
        List<String> detalhes = new ArrayList<>();

        for (var erro : ex.getBindingResult().getFieldErrors()) {
            detalhes.add(erro.getField() + ": " + erro.getDefaultMessage());
        }

        return new ErroResposta("Falha na validação dos dados", detalhes);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErroResposta tratarErroGeral(Exception ex) {
        ex.printStackTrace(); // Imprime o erro completo no console do IntelliJ
        String causa = (ex.getCause() != null) ? ex.getCause().getMessage() : ex.getMessage();
        return new ErroResposta("Serviço temporariamente indisponível", List.of(causa));
    }
}