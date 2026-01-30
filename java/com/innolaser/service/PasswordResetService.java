package com.innolaser.service;

public interface PasswordResetService {

    void solicitarRecuperacion(String email);

    void restablecerPassword(String tokenPlano, String passwordNueva);
}