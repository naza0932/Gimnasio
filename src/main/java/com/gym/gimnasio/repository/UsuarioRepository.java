/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: UsuarioRepository.java
 * Descripción: Permite buscar, guardar y consultar usuarios en la base de datos.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.repository;

import com.gym.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio encargado de realizar consultas y operaciones con los usuarios
 * guardados en la base de datos.
 * También permite buscar usuarios mediante diferentes datos.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    //Buscar un usuario por correo electrónico
    Optional<Usuario> findByEmail(String email);

    //Buscar usuario por correo y cedula para recuperar la contraseña
    Optional<Usuario> findByEmailAndCedula(String email, String cedula);

    //Comprobar si ya existe un correo electrónico igual
    boolean existsByEmail(String email);

    //Comprobar si ya existe una cédula igual
    boolean existsByCedula(String cedula);

    //Comprobar si la cédula pertenece a otro usuario
    boolean existsByCedulaAndIdNot(String cedula, Long id);

    //Buscar el usuario por nombre sin importar mayusculas o minúsculas
    List<Usuario> findByNombreIgnoreCaseContaining(String nombre);

    //Buscar usuarios por rol, los que esten activos
    List<Usuario> findByRolAndActivoTrue(String rol);


}
