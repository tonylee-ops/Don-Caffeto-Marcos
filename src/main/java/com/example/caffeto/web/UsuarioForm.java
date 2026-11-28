package com.example.caffeto.web;

import com.example.caffeto.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos del formulario para registrar un usuario. La contraseña llega en texto plano y se cifra en el servicio. */
public class UsuarioForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80, message = "Máximo 80 caracteres")
    private String nombreCompleto;

    @NotBlank(message = "El usuario es obligatorio")
    @Size(min = 4, max = 30, message = "Entre 4 y 30 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9._-]*$", message = "Solo letras, números, punto, guion y guion bajo, sin espacios")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, max = 60, message = "Entre 6 y 60 caracteres")
    private String password;

    @NotNull(message = "Seleccione un rol")
    private Rol rol;

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
}
