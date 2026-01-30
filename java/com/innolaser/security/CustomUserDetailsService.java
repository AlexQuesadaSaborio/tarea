package com.innolaser.security;

import com.innolaser.model.Usuario;
import com.innolaser.repository.UsuarioRepository;
import java.util.stream.Collectors;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String emailOrUsername) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(emailOrUsername)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + emailOrUsername));
        return User.builder()
                .username(usuario.getEmail())
                .password(usuario.getPassword())
                .disabled(!usuario.isHabilitado())
                .authorities(
                        usuario.getRoles().stream()
                            .map(r -> new SimpleGrantedAuthority(
                                    r.getNombre().startsWith("ROLE_") ? r.getNombre() : "ROLE_" + r.getNombre()
                            ))
                            .collect(Collectors.toList())
                )
                .build();
    }
}