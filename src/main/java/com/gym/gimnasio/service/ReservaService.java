/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: ReservaService.java
 * Descripción: Administra las reservas de clases y sus reglas de creación y cancelación.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.service;

import com.gym.gimnasio.model.Reserva;
import com.gym.gimnasio.model.Clase;
import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.model.EstadoReserva;
import com.gym.gimnasio.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Contiene las reglas para registrar, consultar y cancelar reservas de clases.
 * También comprueba los pagos, horarios y cupos disponibles.
 */
@Service
public class ReservaService {

    //Repositorio para consultar y guardar las reservas
    private final ReservaRepository repo;
    //Servicio para consultar el estado de la membresia
    private final PagoService pagoService;

    /**
     * Constructor para recibir los servicios necesarios.
     *
     * @param repo repositorio para trabajar con las reservas.
     * @param pagoService servicio para comprobar el estado de los pagos.
     */
    public ReservaService(ReservaRepository repo, PagoService pagoService){
        this.repo = repo;
        this.pagoService = pagoService;
    }

    /**
     * Consulta todas las reservas de una clase.
     *
     * @param clase clase de la que se desean consultar las reservas.
     * @return lista de reservas de la clase.
     */
    public List<Reserva> listarPorClase(Clase clase) {
        return repo.findByClase(clase);
    }

    /**
     * Consulta únicamente las reservas activas de una clase.
     *
     * @param clase clase de la que se desean consultar las reservas.
     * @return lista de reservas activas.
     */
    public List<Reserva> listarActivasPorClase(Clase clase) {
        return repo.findByClaseAndEstado(clase, EstadoReserva.ACTIVA);
    }

    /**
     * Consulta todas las reservas realizadas por un cliente.
     *
     * @param cliente cliente del que se desean consultar las reservas.
     * @return lista de reservas del cliente.
     */
    public List<Reserva> listarPorCliente(Usuario cliente) {
        return repo.findByClienteOrderByClaseFechaAsc(cliente);
    }

    /**
     * Consulta todas las reservas registradas en el sistema.
     *
     * @return lista de todas las reservas.
     */
    public List<Reserva> listarTodas() {
        return repo.findAll();
    }

    /**
     * Consulta las reservas según su estado.
     *
     * @param estado estado que se desea buscar.
     * @return lista de reservas con el estado indicado.
     */
    public List<Reserva> listarPorEstado(EstadoReserva estado) {
        return repo.findByEstado(estado);
    }

    /**
     * Consulta las reservas de una clase según su estado.
     *
     * @param clase clase de la que se desean consultar las reservas.
     * @param estado estado de las reservas que se desea buscar.
     * @return lista de reservas que cumplen con ambos criterios.
     */
    public List<Reserva> listarPorClaseYEstado(Clase clase, EstadoReserva estado) {
        return repo.findByClaseAndEstado(clase, estado);
    }

    /**
     * Registra una reserva después de comprobar que se cumplan las reglas.
     *
     * @param cliente cliente que desea realizar la reserva.
     * @param clase clase que el cliente desea reservar.
     * @return la reserva guardada en la base de datos.
     * @throws IllegalArgumentException si el cliente no está al día, la clase no está disponible,
     *                                  existe otra reserva en el mismo horario o no hay cupos.
     */
    @Transactional 
    public Reserva crear(Usuario cliente, Clase clase) {

        //Comprobar que el cliente este al día con la membresia y pagos
        if(!pagoService.estaAlDia(cliente)) {

            throw new IllegalArgumentException("No puede reservar clases porque su membresia esta vencida o tiene pagos pendientes!");


        }

        //Comprobar que la clase no este cancelada
        if(clase.isCancelada()) {

            throw new IllegalArgumentException("No puede reservar una clase que fue cancelada");


        }

        //Comprobar que la clase no finalizo ya
        LocalDateTime fechaHoraFin = LocalDateTime.of(clase.getFecha(), clase.getHoraFin());

        if(!LocalDateTime.now().isBefore(fechaHoraFin)) {

            throw new IllegalArgumentException("No se puede reservar una clase que ya finalizo");


        }

        //Comprobar si el cliente ya tiene una reserva en esa clase
        if(repo.existsByClienteAndClaseAndEstado(cliente, clase, EstadoReserva.ACTIVA)) {

            throw new IllegalArgumentException("Ya tiene una reserva activa para esta clase!");


        }

        //Consultar si las reservas del cliente se traslapan con la clase que quiere reservar
        List<Reserva> reservasTraslapadas = repo.buscarReservasTraslapadas(cliente, EstadoReserva.ACTIVA, clase.getFecha(), clase.getHoraInicio(), clase.getHoraFin());

        //Comprobar si el cliente tiene otra clase en el mismo horario
        if(!reservasTraslapadas.isEmpty()) {

            throw new IllegalArgumentException("Ya tiene otra reserva en ese horario!");

        }

        //Consultar las reservas activas de la clase
        List<Reserva> reservas = repo.findByClaseAndEstado(clase, EstadoReserva.ACTIVA);

        //Comprobar si hay cupos disponibles
        if (reservas.size() >= clase.getCapacidad()) {
            throw new IllegalArgumentException("No hay cupos disponibles para esta clase, lo sentimos");
        }

        //Crear y guardar la nueva reserva
        Reserva reserva = new Reserva(cliente, clase);

        return repo.save(reserva);

    }

    /**
     * Cancela una reserva realizada por un cliente.
     *
     * @param id identificador de la reserva que se desea cancelar.
     * @param cliente cliente que solicita la cancelación.
     * @throws IllegalArgumentException si la reserva no existe, no pertenece al cliente,
     *                                  ya está cancelada o pasó el límite permitido.
     */
    @Transactional 
    public void cancelarPorCliente(Long id, Usuario cliente) {

        //Buscar la reserva por su ID
        Reserva reserva = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));

        //Comprobar que la reserva pertenece al cliente
        if (!reserva.getCliente().getId().equals(cliente.getId())){
            throw new IllegalArgumentException("No puede cancelar una reserva de otro cliente");
        }

        //Comprobar que la reserva este activa
        if (reserva.getEstado() != EstadoReserva.ACTIVA) {
            throw new IllegalArgumentException("La reserva ya esta cancelada");
        }

        //Obtener la fecha así como la hora de incio de la clase
        Clase clase = reserva.getClase();

        LocalDateTime fechaHoraInicio = LocalDateTime.of(clase.getFecha(), clase.getHoraInicio());

        //Calcular el limite de 15 minutos despues del inicio
        LocalDateTime limiteCancelacion = fechaHoraInicio.plusMinutes(15);

        //Comprobar que no haya pasado más de los 15 minutos
        if (LocalDateTime.now().isAfter(limiteCancelacion)){
            throw new IllegalArgumentException("Ya pasaron los 15 minutos permitidos para cancelar");
        }

        //Cambiar el estado de la reserva
        reserva.setEstado(EstadoReserva.CANCELADA);
        repo.save(reserva);
    }

    /**
     * Permite que un entrenador cancele una reserva de un cliente.
     *
     * @param id identificador de la reserva que se desea cancelar.
     * @throws IllegalArgumentException si la reserva no existe o ya está cancelada.
     */
    @Transactional 
    public void cancelarPorEntrenador(Long id) {

        //Buscar la reserva por su ID
        Reserva reserva = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));

        //Comprobar que la reserva este activa
        if (reserva.getEstado() != EstadoReserva.ACTIVA) {
            throw new IllegalArgumentException("La reserva ya esta cancelada");
        }

        //Cambiar el estado de la reserva
        reserva.setEstado(EstadoReserva.CANCELADA);
        repo.save(reserva);
    }

    /**
     * Cancela todas las reservas activas de una clase.
     *
     * @param clase clase cuyas reservas se desean cancelar.
     */
    @Transactional 
    public void cancelarReservasDeClase(Clase clase) {

        //Consultar las reservas activas de la clase
        List<Reserva> reservas = listarActivasPorClase(clase);

        //Cambiar el estado de cada reserva a cancelada
        for (Reserva reserva : reservas) {
            reserva.setEstado(EstadoReserva.CANCELADA);
            repo.save(reserva);
        }
    }
    
}
