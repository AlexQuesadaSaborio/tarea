package com.innolaser.service;

import com.innolaser.model.PasswordResetToken;
import com.innolaser.model.Usuario;

public interface ResetTokenService {

    String crearTokenParaUsuario(Usuario usuario);

    PasswordResetToken validarToken(String tokenPlano);

    void marcarTokenComoUsado(PasswordResetToken token);
}