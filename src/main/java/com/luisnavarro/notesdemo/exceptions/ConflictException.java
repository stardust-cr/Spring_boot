package com.luisnavarro.notesdemo.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


@ResponseStatus(HttpStatus.CONFLICT) // Esto hace que Spring devuelva 409 automáticamente
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super("ERROR 409");
    }
}

