package br.com.librassign.auth.exception;

import java.util.UUID;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(UUID id) {
        super("Usuário não encontrado: " + id);
    }

    public UserNotFoundException(String email) {
        super("Usuário não encontrado: " + email);
    }
}
