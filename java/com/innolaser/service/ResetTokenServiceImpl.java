package com.innolaser.service;

import com.innolaser.model.PasswordResetToken;
import com.innolaser.model.Usuario;
import com.innolaser.repository.PasswordResetTokenRepository;
import com.innolaser.util.TokenUtil;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ResetTokenServiceImpl implements ResetTokenService {

    private final PasswordResetTokenRepository tokenRepository;

    public ResetTokenServiceImpl(PasswordResetTokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    @Override
    public String crearTokenParaUsuario(Usuario usuario) {

        String tokenPlano = UUID.randomUUID().toString();
        String tokenHash = TokenUtil.sha256(tokenPlano);

        PasswordResetToken entity = new PasswordResetToken();
        entity.setUsuario(usuario);
        entity.setTokenHash(tokenHash);
        entity.setFechaExpiracion(LocalDateTime.now().plusMinutes(15));
        entity.setUsado(false);

        tokenRepository.save(entity);

        return tokenPlano;
    }

    @Override
    public PasswordResetToken validarToken(String tokenPlano) {

        String tokenHash = TokenUtil.sha256(tokenPlano);

        PasswordResetToken token = tokenRepository.findByTokenHashAndUsadoFalse(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException("Token inválido o ya fue usado."));

        if (token.estaExpirado()) {
            throw new IllegalArgumentException("El enlace ha expirado.");
        }

        return token;
    }

    @Override
    public void marcarTokenComoUsado(PasswordResetToken token) {
        token.setUsado(true);
        tokenRepository.save(token);
    }
}