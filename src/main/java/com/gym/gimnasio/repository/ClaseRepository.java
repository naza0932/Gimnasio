/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: ClaseRepository.java
 * Descripción: Permite buscar y consultar las clases guardadas en la base de datos.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.repository;

import com.gym.gimnasio.model.Clase;
import com.gym.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio que permite realizar consultas de las clases en la base de datos.
 * Utiliza JpaRepository para tener disponibles las operaciones básicas.
 */
public interface ClaseRepository extends JpaRepository<Clase, Long>{

    //Buscar clases asignadas a un entrenador con su fecha determinada
    List<Clase> findByEntrenadorAndFecha(Usuario entrenador, LocalDate fecha);

    //Buscar la clase por fecha
    List<Clase> findByFecha(LocalDate fecha);

    //Buscar las clases activas del ENTRENADOR con fecha determinada
    List<Clase> findByEntrenadorAndFechaAndCanceladaFalse(Usuario entrenador, LocalDate fecha);

    //Buscar las clases que se encuentran entre dos fechas
    List<Clase> findByFechaBetweenOrderByFechaAscHoraInicioAsc(LocalDate fechaInicio, LocalDate fechaFin);

    

    
}
