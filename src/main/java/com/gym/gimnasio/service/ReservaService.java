package com.gym.gimnasio.service;

import com.gym.gimnasio.model.Reserva;
import com.gym.gimnasio.model.Clase;
import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.model.EstadoReserva;
import com.gym.gimnasio.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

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

    //Registrar una reserva
    @Transactional 
    public Reserva crear(Usuario cliente, Clase clase) {

        //Comprobar que el cliente este al día con la membresia y pagos
        if(!pagoService.estaAlDia(cliente)) {

            throw new IllegalArgumentException("No puede reservar clases porque su membresia esta vencida o tiene pagos pendientes!");


        }

        //Comprobar si el cliente ya tiene una reserva en esa clase
        if(repo.existsByClienteAndClaseAndEstado(cliente, clase, EstadoReserva.ACTIVA)) {

            throw new IllegalArgumentException("Ya tiene una reserva activa para esta clase!");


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
    
}
