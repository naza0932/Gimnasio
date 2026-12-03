package com.gym.gimnasio.repository;

import com.gym.gimnasio.model.Reserva;
import com.gym.gimnasio.model.Clase;
import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.model.EstadoReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    //Consultar las reservas de una clase
    List<Reserva> findByClase(Clase clase);

    //Consultar las reserva activas de una clase
    List<Reserva> findByClaseAndEstado(Clase clase, EstadoReserva estado);

    //Comprobar si un cliente ya tiene una reserva en una clase dependiendo su estado
    boolean existsByClienteAndClaseAndEstado(Usuario cliente, Clase clase, EstadoReserva estado);

    //Consulta las reservas activas del cliente
    List<Reserva> findByClienteAndEstado(Usuario cliente, EstadoReserva estado);

    //Consultar todas las reservas del cliente ordenadas por fecha
    List<Reserva> findByClienteOrderByClaseFechaAsc(Usuario cliente);

    //Consultar reservas segun el estado
    List<Reserva> findByEstado(EstadoReserva estado);
    
    //Buscar reservas del cliente que se traslapan en una fecha
    @Query("SELECT r FROM Reserva r " + 
    "WHERE r.cliente = :cliente " + 
    "AND r.estado = :estado " + 
    "AND r.clase.fecha = :fecha " + 
    "AND r.clase.horaInicio < :horaFin " + 
    "AND r.clase.horaFin > :horaInicio")
    List<Reserva> buscarReservasTraslapadas(@Param("cliente") Usuario cliente, @Param("estado") EstadoReserva estado, @Param("fecha") LocalDate fecha, @Param("horaInicio") LocalTime horaInicio, @Param("horaFin") LocalTime horaFin);
    
}
