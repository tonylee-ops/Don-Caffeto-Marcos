package com.example.caffeto.service;

import com.example.caffeto.model.Rol;
import com.example.caffeto.model.Usuario;
import com.example.caffeto.repository.UsuarioRepository;
import com.example.caffeto.web.UsuarioForm;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestiona los usuarios y le dice a Spring Security cómo buscarlos al iniciar sesión.
 */
@Service
@Transactional
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Spring Security llama a este método con el usuario escrito en el login. */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
        return User.withUsername(u.getUsername())
                .password(u.getPassword())
                .roles(u.getRol().name())
                .disabled(!u.isActivo())
                .build();
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByRolAscNombreCompletoAsc();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + username));
    }

    @Transactional(readOnly = true)
    public boolean usernameDisponible(String username) {
        return !usuarioRepository.existsByUsernameIgnoreCase(username);
    }

    public Usuario crear(UsuarioForm form) {
        Usuario u = new Usuario(
                form.getNombreCompleto().trim(),
                form.getUsername().trim().toLowerCase(),
                passwordEncoder.encode(form.getPassword()),
                form.getRol());
        return usuarioRepository.save(u);
    }

    /**
     * Activa o desactiva un usuario. Un usuario no puede desactivarse a sí mismo
     * y siempre debe quedar al menos un administrador activo.
     */
    public void cambiarEstado(Long id, boolean activo, String usernameActual) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));
        if (!activo) {
            if (u.getUsername().equals(usernameActual)) {
                throw new IllegalStateException("No puede desactivar su propio usuario");
            }
            if (u.getRol() == Rol.ADMIN && u.isActivo()
                    && usuarioRepository.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
                throw new IllegalStateException("Debe quedar al menos un administrador activo");
            }
        }
        u.setActivo(activo);
    }

    /** Crea un usuario solo si todavía no existe uno con ese nombre (lo usa la carga inicial). */
    public void crearSiNoExiste(String nombre, String username, String passwordPlano, Rol rol) {
        if (usuarioRepository.findByUsername(username).isEmpty()) {
            usuarioRepository.save(new Usuario(nombre, username, passwordEncoder.encode(passwordPlano), rol));
        }
    }
}
