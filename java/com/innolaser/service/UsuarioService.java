package com.innolaser.service;

import com.innolaser.model.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    
    List<Usuario> listarUsuarios();
    List<Usuario> listarUsuariosFiltrados(String q, String rol, Boolean habilitado);
    Optional<Usuario> buscarPorEmail(String email);
    Optional<Usuario> buscarPorId(Long id);
    boolean existePorEmail(String email);
    void registrarUsuario(Usuario usuario, String confirmPassword);
    void actualizarPerfil(String emailActual, String nombre, String nuevoEmail, String passwordPlano);
    void inhabilitarCuenta(String emailActual);
    void inhabilitarPorId(Long id);
    void guardarAdmin(Usuario usuario, String rolNombre);
    void actualizarPasswordPorEmail(String email, String passwordPlano);
}