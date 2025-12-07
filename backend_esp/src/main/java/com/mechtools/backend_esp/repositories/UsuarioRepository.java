package com.mechtools.backend_esp.repositories;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import com.mechtools.backend_esp.entities.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    // Spring creará automáticamente los métodos básicos de CRUD
    
    // Método para buscar usuario por nombre de usuario
    Optional<Usuario> findByUsuario(String usuario);
    
    // Método para buscar usuario por correo
    Optional<Usuario> findByCorreo(String correo);
    
    // Método para buscar usuario por nombre de usuario y contraseña
    Optional<Usuario> findByUsuarioAndContrasena(String usuario, String contrasena);
    
    // Método para buscar usuario por correo y contraseña
    Optional<Usuario> findByCorreoAndContrasena(String correo, String contrasena);
}