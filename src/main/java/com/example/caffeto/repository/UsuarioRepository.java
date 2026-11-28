package com.example.caffeto.repository;

import com.example.caffeto.model.Rol;
import com.example.caffeto.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);

    List<Usuario> findAllByOrderByRolAscNombreCompletoAsc();

    long countByRolAndActivoTrue(Rol rol);
}
