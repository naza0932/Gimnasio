/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: UsuarioDetailsService.java
 * Descripción: Busca los usuarios para permitir el inicio de sesión en el sistema.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.service;

import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Clase encargada de buscar los usuarios que intentan iniciar sesión.
 * Proporciona a Spring Security los datos necesarios para comprobar su acceso.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    //Repositorio para buscar los usuarios
    private final UsuarioRepository repo;

    /**
     * Constructor que recibe el repositorio de usuarios.
     *
     * @param repo permite buscar los usuarios en la base de datos.
     */
    public UsuarioDetailsService(UsuarioRepository repo) {
        this.repo = repo;
    }

    /**
     * Busca un usuario por su correo electrónico para iniciar sesión.
     *
     * @param email correo electrónico que utiliza el usuario para ingresar.
     * @return datos del usuario que Spring Security utiliza para comprobar el acceso.
     * @throws UsernameNotFoundException si no se encuentra un usuario con ese correo.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("El usuario no encontrado: " + email));

        //Crear los datos para Spring Security para autenticar al usuario
        return User.withUsername(u.getEmail())
                .password(u.getPassword())
                .roles(u.getRol())
                .disabled(!u.isActivo())
                .build();
    }
    
}