package com.innolaser.service;

import com.innolaser.model.PasswordResetToken;
import com.innolaser.model.Usuario;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UsuarioService usuarioService;
    private final ResetTokenService resetTokenService;
    private final EmailSender emailSender;

    public PasswordResetServiceImpl(UsuarioService usuarioService,
            ResetTokenService resetTokenService,
            EmailSender emailSender) {
        this.usuarioService = usuarioService;
        this.resetTokenService = resetTokenService;
        this.emailSender = emailSender;
    }

    @Override
    public void solicitarRecuperacion(String email) {

        Usuario usuario = usuarioService.buscarPorEmail(email).orElse(null);

        if (usuario == null) {
            return;
        }

        String tokenPlano = resetTokenService.crearTokenParaUsuario(usuario);

        String nombre = "Usuario";
        if (usuario.getNombre() != null && !usuario.getNombre().trim().isEmpty()) {
            nombre = usuario.getNombre();
        }

        emailSender.enviarRecuperacionPassword(email, nombre, tokenPlano);
    }

    @Override
    public void restablecerPassword(String tokenPlano, String passwordNueva) {

        PasswordResetToken token = resetTokenService.validarToken(tokenPlano);

        String email = token.getUsuario().getEmail();
        usuarioService.actualizarPasswordPorEmail(email, passwordNueva);

        resetTokenService.marcarTokenComoUsado(token);
    }
}