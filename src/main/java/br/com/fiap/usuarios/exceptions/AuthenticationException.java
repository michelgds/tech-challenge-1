package br.com.fiap.usuarios.exceptions;

public class AuthenticationException extends RuntimeException {
    public AuthenticationException() {
        super("Login ou senha inválidos");
    }
}

