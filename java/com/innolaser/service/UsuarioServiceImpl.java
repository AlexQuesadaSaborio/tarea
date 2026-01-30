package com.innolaser.service;

import com.innolaser.model.Rol;
import com.innolaser.model.Usuario;
import com.innolaser.repository.UsuarioRepository;
import com.innolaser.util.PasswordPolicyValidator;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolService rolService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final PasswordPolicyValidator passwordPolicyValidator;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository, RolService rolService,
            BCryptPasswordEncoder passwordEncoder, PasswordPolicyValidator passwordPolicyValidator) {
        this.usuarioRepository = usuarioRepository;
        this.rolService = rolService;
        this.passwordEncoder = passwordEncoder;
        this.passwordPolicyValidator = passwordPolicyValidator;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarUsuariosFiltrados(String q, String rol, Boolean habilitado) {

        String qLimpio = (q == null) ? "" : q.trim();
        String rolLimpio = (rol == null) ? "" : rol.trim();

        return usuarioRepository.buscarConFiltros(qLimpio, rolLimpio, habilitado);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existePorEmail(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public void registrarUsuario(Usuario usuario, String confirmPassword) throws DataAccessException {

        if (usuario == null) {
            throw new IllegalArgumentException("Usuario inválido.");
        }

        String nombre = usuario.getNombre();
        String email = usuario.getEmail();
        String password = usuario.getPassword();

        if (passwordPolicyValidator.esVacio(nombre)
                || passwordPolicyValidator.esVacio(email)
                || passwordPolicyValidator.esVacio(password)
                || passwordPolicyValidator.esVacio(confirmPassword)) {
            throw new IllegalArgumentException("Faltan campos obligatorios.");
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }

        if (!passwordPolicyValidator.esPasswordSegura(password)) {
            throw new IllegalArgumentException("La contraseña debe tener mínimo 8 caracteres, una mayúscula, una minúscula y un número.");
        }

        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }

        usuario.setPassword(passwordEncoder.encode(password));

        if (usuario.getRoles() == null || usuario.getRoles().isEmpty()) {
            Rol rolUsuario = rolService.buscarPorNombre("USUARIO");

            if (rolUsuario == null) {
                throw new IllegalStateException("No se encontró el rol USUARIO en la base de datos.");
            }
            usuario.getRoles().add(rolUsuario);
        }
        usuario.setHabilitado(true);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void actualizarPerfil(String emailActual, String nombre, String nuevoEmail, String passwordPlano) {

        Usuario usuario = usuarioRepository.findByEmail(emailActual)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        if (passwordPolicyValidator.esVacio(nombre) || passwordPolicyValidator.esVacio(nuevoEmail)) {
            throw new IllegalArgumentException("Campos obligatorios incompletos.");
        }

        Usuario existente = usuarioRepository.findByEmail(nuevoEmail).orElse(null);
        if (existente != null && !existente.getId().equals(usuario.getId())) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }

        usuario.setNombre(nombre);
        usuario.setEmail(nuevoEmail);

        if (passwordPlano != null && !passwordPlano.isBlank()) {

            if (!passwordPolicyValidator.esPasswordSegura(passwordPlano)) {
                throw new IllegalArgumentException(
                        "La contraseña debe tener mínimo 8 caracteres, una mayúscula, una minúscula y un número."
                );
            }
            usuario.setPassword(passwordEncoder.encode(passwordPlano));
        }
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void inhabilitarPorId(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        if (usuario.isProtegido()) {
            throw new IllegalStateException("Usuario principal no puede ser eliminado.");
        }

        usuario.setHabilitado(false);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void inhabilitarCuenta(String emailActual) {

        Usuario usuario = usuarioRepository.findByEmail(emailActual)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        inhabilitarPorId(usuario.getId());
    }

    @Override
    @Transactional
    public void guardarAdmin(Usuario usuario, String rolNombre) {

        if (usuario == null) {
            throw new IllegalArgumentException("Usuario inválido.");
        }

        if (passwordPolicyValidator.esVacio(usuario.getNombre()) || passwordPolicyValidator.esVacio(usuario.getEmail())) {
            throw new IllegalArgumentException("Nombre y correo son obligatorios.");
        }
        Usuario existente = usuarioRepository.findByEmail(usuario.getEmail()).orElse(null);

        if (existente != null && (usuario.getId() == null || !existente.getId().equals(usuario.getId()))) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }

        if (passwordPolicyValidator.esVacio(rolNombre)) {
            throw new IllegalArgumentException("Debe seleccionar un rol.");
        }
        Rol rol = rolService.buscarPorNombre(rolNombre);

        if (rol == null) {
            throw new IllegalArgumentException("Rol inválido.");
        }
        usuario.getRoles().clear();
        usuario.getRoles().add(rol);

        boolean esNuevo = (usuario.getId() == null);

        if (esNuevo) {
            if (passwordPolicyValidator.esVacio(usuario.getPassword())) {
                throw new IllegalArgumentException("La contraseña es obligatoria.");
            }

            if (!passwordPolicyValidator.esPasswordSegura(usuario.getPassword())) {
                throw new IllegalArgumentException("La contraseña no cumple con la política de seguridad.");
            }
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
            usuario.setHabilitado(true);
        } else {
            if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {

                if (!passwordPolicyValidator.esPasswordSegura(usuario.getPassword())) {
                    throw new IllegalArgumentException("La contraseña no cumple con la política de seguridad.");
                }

                usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
            } else {
                Usuario usuarioBD = usuarioRepository.findById(usuario.getId())
                        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

                usuario.setPassword(usuarioBD.getPassword());
            }
        }
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void actualizarPasswordPorEmail(String email, String passwordPlano) {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("El correo no está registrado."));

        if (passwordPolicyValidator.esVacio(passwordPlano)) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }

        if (!passwordPolicyValidator.esPasswordSegura(passwordPlano)) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener mínimo 8 caracteres, una mayúscula, una minúscula y un número."
            );
        }

        usuario.setPassword(passwordEncoder.encode(passwordPlano));
        usuarioRepository.save(usuario);
    }
}
