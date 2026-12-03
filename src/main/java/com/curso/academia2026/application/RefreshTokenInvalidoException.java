package com.curso.academia2026.application;

public class RefreshTokenInvalidoException extends CredenciaisInvalidasException {

    public RefreshTokenInvalidoException() {
        super("Refresh token inválido ou expirado");
    }
}
