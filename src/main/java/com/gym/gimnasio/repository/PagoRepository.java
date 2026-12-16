/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: PagoRepository.java
 * Descripción: Permite consultar el historial y el último pago de cada cliente.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.repository;

import com.gym.gimnasio.model.Pago;
import com.gym.gimnasio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio que permite realizar consultas de los pagos en la base de datos.
 * Utiliza JpaRepository para tener disponibles las operaciones básicas.
 */
public interface PagoRepository extends JpaRepository <Pago, Long> {

    //Consultar el historial de pagos de un cliente
    List<Pago> findByClienteOrderByFechaPagoDescIdDesc(Usuario cliente);

    //Buscar el ultimo pago registrado de un cliente
    Optional<Pago> findFirstByClienteOrderByFechaPagoDescIdDesc(Usuario cliente);
    
}
