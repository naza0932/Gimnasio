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

@Service
public class ReservaService {

    private final ReservaRepository repo;
    //Servicio para consultar el estado de la membresia
    private final PagoService pagoService;

    //Constructor para recibir los servicios
    public ReservaService(ReservaRepository repo, PagoService pagoService){
        this.repo = repo;
        this.pagoService = pagoService;
    }

    //Consultar las reservas de una clase
    public List<Reserva> listarPorClase(Clase clase) {
        return repo.findByClase(clase);
    }

    //Consultar solo reservas activas de una clase
    public List<Reserva> listarActivasPorClase(Clase clase) {
        return repo.findByClaseAndEstado(clase, EstadoReserva.ACTIVA);
    }

    //Consultar todas las reservas del cliente
    public List<Reserva> listarPorCliente(Usuario cliente) {
        return repo.findByClienteOrderByClaseFechaAsc(cliente);
    }

    //Consultar todas las reservas como ENTRENADOR
    public List<Reserva> listarTodas() {
        return repo.findAll();
    }

    //Consultar reservas filtradas por estado
    public List<Reserva> listarPorEstado(EstadoReserva estado) {
        return repo.findByEstado(estado);
    }

    //Consultar reservas de una clase según su estado
    public List<Reserva> listarPorClaseYEstado(Clase clase, EstadoReserva estado) {
        return repo.findByClaseAndEstado(clase, estado);
    }

    //Registrar una reserva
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

        //Consultar las reservas activas del cliente
        List<Reserva> reservasCliente = repo.findByClienteAndEstado(cliente, EstadoReserva.ACTIVA);

        //Comprobar si el cliente tiene otra clase en el mismo horario
        for (Reserva reservaExistente : reservasCliente){

            Clase otraClase = reservaExistente.getClase();

            //Comprobar que la clase sea en la misma fecha
            if (clase.getFecha().equals(otraClase.getFecha())){

                //Comprobar si los horarios chocan (superponen)
                if (clase.getHoraInicio().isBefore(otraClase.getHoraFin()) && clase.getHoraFin().isAfter(otraClase.getHoraInicio())) {
                    throw new IllegalArgumentException("Ya tiene otra reserva en ese horario");
                }
            }
        }

        //Consultar las reservas activas de la clase
        List<Reserva> reservas = repo.findByClaseAndEstado(clase, EstadoReserva.ACTIVA);

        //Comprobar si hay cupos disponibles
        if (reservas.size() >= clase.getCapacidad()) {
            throw new IllegalArgumentException("No hay cupos disponibles para esta clase, lo sentimos");
        }

        Reserva reserva = new Reserva(cliente, clase);

        return repo.save(reserva);

    }

    //Cancelar una reserva realizada por el cliente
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

    //El entrenador puede cancelar una reserva de un cliente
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

    //Cancelar todas las reservas activas de una clase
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
