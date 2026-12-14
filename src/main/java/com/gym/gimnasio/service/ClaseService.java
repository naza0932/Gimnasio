package com.gym.gimnasio.service;

import com.gym.gimnasio.model.Clase;
import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.model.ReporteClase;
import com.gym.gimnasio.model.Reserva;
import com.gym.gimnasio.model.EstadoReserva;
import com.gym.gimnasio.repository.ClaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.time.LocalDate;
import java.util.ArrayList;

@Service
public class ClaseService {

    private final ClaseRepository repo;
    private final ReservaService reservaService;

    public ClaseService(ClaseRepository repo, ReservaService reservaService){
        this.repo = repo;
        this.reservaService = reservaService;
    }

    //Listar todas las clases
    public List<Clase> listar(){
        return repo.findAll();
    }

    //Buscar clases dentro de un rango de fechas
    public List<Clase> listarPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin){
        return repo.findByFechaBetweenOrderByFechaAscHoraInicioAsc(fechaInicio, fechaFin);
    }

    //Generar el reporte de clases por rango de fechas con los datos
    public List<ReporteClase> generarReporte(LocalDate fechaInicio, LocalDate fechaFin){

        //Buscar las clases que se encuentran dentro del rango de fechas
        List<Clase> clases = listarPorRangoFechas(fechaInicio, fechaFin);

        //Lista para guardar los resultados del reporte
        List<ReporteClase> reportes = new ArrayList<>();

        //Recorrer cada clase encontrada
        for (Clase clase : clases){

            //Consultar las reservas activas de la clase
            List<Reserva> activas = reservaService.listarPorClaseYEstado(clase, EstadoReserva.ACTIVA);

            //Consultar las reservas canceladas de la clase
            List<Reserva> canceladas = reservaService.listarPorClaseYEstado(clase, EstadoReserva.CANCELADA);

            //Crear lista con los clientes matriculados
            List<Usuario> clientes = new ArrayList<>();

            //Obtener el cliente de cada reserva activa
            for (Reserva reserva : activas){
                clientes.add(reserva.getCliente());
            }

            //Guardar los datos de la clase en el reporte
            ReporteClase datos = new ReporteClase(clase, activas.size(), canceladas.size(), clientes);
            reportes.add(datos);
        }

        return reportes;
    }

    //Buscar una clase por ID
    public Clase buscarPorId(Long id){
        return repo.findById(id)
                 .orElseThrow(() -> new IllegalArgumentException("Clase no encontrada:" +id));
    }

    //Crear una clase
    @Transactional 
    public Clase crear(Clase clase){

        //Comprobar que el entrenador esta activo y su rol correcto
        if (clase.getEntrenador() == null || !clase.getEntrenador().isActivo() || !"ENTRENADOR".equals(clase.getEntrenador().getRol())) {

            throw new IllegalArgumentException("Debe seleccionar un entrenador activo!");

        }

        //Calcular la hora de finalización sumando una hora
        clase.setHoraFin(clase.getHoraInicio().plusHours(1));

        //Buscar las clases que tiene el entrenador en esa fecha
        List<Clase> clases = repo.findByEntrenadorAndFechaAndCanceladaFalse(clase.getEntrenador(), clase.getFecha());

        //Comprobar que no existe horarios superpuestos
        for(Clase existente : clases){
            if (clase.getHoraInicio().isBefore(existente.getHoraFin()) && clase.getHoraFin().isAfter(existente.getHoraInicio())){
                throw new IllegalArgumentException("El entrenador ya tiene una clase en ese horario");
            }
        }

        return repo.save(clase);

    }

    //Actualiar una clase
    @Transactional 
    public Clase actualizar(Long id, Clase datos){

        //Buscar la clase que se quiere modificar
        Clase existente = buscarPorId(id);

        //Comprobar que el entrenador este activo y sea rol entrenador
        if (datos.getEntrenador() == null || !datos.getEntrenador().isActivo() || !"ENTRENADOR".equals(datos.getEntrenador().getRol())){

            throw new IllegalArgumentException("Debe seleccionar un entrenador activo");
        }

        //Actualizar los datos de la clase
        existente.setNombre(datos.getNombre());
        existente.setTipo(datos.getTipo());
        existente.setEntrenador(datos.getEntrenador());
        existente.setFecha(datos.getFecha());
        existente.setHoraInicio(datos.getHoraInicio());
        existente.setCapacidad(datos.getCapacidad());

        //Calcular nuevamente la hora de finalización
        existente.setHoraFin(existente.getHoraInicio().plusHours(1));

        //Buscar la clase del entrenador en esa fecha
        List<Clase> clases = repo.findByEntrenadorAndFechaAndCanceladaFalse(existente.getEntrenador(), existente.getFecha());

        //Comprobar que no existe horario superpuestos
        for (Clase otraClase : clases){

            //Evitar comparar la clase consigo misma
            if (existente.getId().equals(otraClase.getId())){
                continue;
            }

            if (existente.getHoraInicio().isBefore(otraClase.getHoraFin()) && existente.getHoraFin().isAfter(otraClase.getHoraInicio())){

                throw new IllegalArgumentException("El entrenador ya tiene una clase en ese horario");
            }
        }

        return repo.save(existente);
    }


    //Cancelar una clase y sus reservas activas
    @Transactional 
    public void cancelar(Long id){

        //Buscar la clase que se quiere cancelar
        Clase clase = buscarPorId(id);

        //Comprobar si la clase ya fue cancelada
        if (clase.isCancelada()) {
            throw new IllegalArgumentException("Esta clase ya fue cancelada");
        }

        //Marcar la clase como cancelada
        clase.setCancelada(true);
        repo.save(clase);

        //Cancelar todas las reservas activas de la clase
        reservaService.cancelarReservasDeClase(clase);
    
    }

    
}
