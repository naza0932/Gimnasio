package com.gym.gimnasio.service;

import com.gym.gimnasio.model.Pago;
import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.repository.PagoRepository;
import com.gym.gimnasio.repository.UsuarioRepository;
import com.gym.gimnasio.model.ReporteMoroso;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.time.LocalDate;
import java.math.BigDecimal;

//Contiene la logica de los pagos y su estado de membresia
@Service
public class PagoService {

    //Repositorio para trabajar con clientes y pago
    private final PagoRepository repo;
    private final UsuarioRepository usuarioRepo;

    //Constructor para recibir los repositorios
    public PagoService(PagoRepository repo, UsuarioRepository usuarioRepo) {
        this.repo = repo;
        this.usuarioRepo = usuarioRepo;
    }

    //Registrar un pago 
    @Transactional
    public Pago crear(Pago pago){

        //Comprobrar que se haya seleccionado un cliente
        if (pago.getCliente() == null || pago.getCliente().getId() == null){
            throw new IllegalArgumentException("Debe seleccionar un cliente por favor");
        }

        //Buscar cliente por ID
        Usuario cliente = usuarioRepo.findById(pago.getCliente().getId()).orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado"));

        //Comprobar que el cliente si esta activo y su rol sea el corrrespondiente
        if (!cliente.isActivo() || !"CLIENTE".equals(cliente.getRol())) {
            throw new IllegalArgumentException("El cliente no se encuentra activo!");
        }

        //Comprobar si el monto es mayor que cero
        if (pago.getMonto() == null || pago.getMonto().compareTo(BigDecimal.ZERO) <=0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero");
        }

        //La fecha de pago debe ser obligatoria
        if (pago.getFechaPago() == null) {
            throw new IllegalArgumentException("La fecha de pago es obligatoria!");
        }

        //Comprobar la fecha de vencimiento
        if (pago.getFechaVencimiento() == null || !pago.getFechaVencimiento().isAfter(pago.getFechaPago())) {
            throw new IllegalArgumentException("La fecha de vencimiento debe ser posterior a la fecha de pago");
        }

        //Se asigna el cliente encontrado al pago
        pago.setCliente(cliente);

        //Guardar el pago
        return repo.save(pago);
       
    }

    //Se contulta el historial de pagos de un cliente
    public List<Pago> listarPorCliente(Usuario cliente) {
        return repo.findByClienteOrderByFechaPagoDescIdDesc(cliente);
    }

    //Buscar el ultimo pago de un cliente
    public Optional<Pago> ultimoPago(Usuario cliente) {
        return repo.findFirstByClienteOrderByFechaPagoDescIdDesc(cliente);
    }

    //Comprobar si el cliente esta al día con la membresia
    public boolean estaAlDia(Usuario cliente) {

        //Buscar el ultimo pago del cliente
        Optional<Pago> ultimo = ultimoPago(cliente);

        //Si el cliente no tiene pagos es porque esta moroso
        if (ultimo.isEmpty()) {
            return false;
        }

        //Comprobar si la fecha de vencimiento paso
        return !LocalDate.now().isAfter(ultimo.get().getFechaVencimiento());
    }

    //Listar los clientes morosos
    public List<Usuario> listarMorosos() {

        //Buscar los clientes que estan activos
        List<Usuario> clientes = usuarioRepo.findByRolAndActivoTrue("CLIENTE");

        //Crear la lista para guardar los clientes morosos
        List<Usuario> morosos = new ArrayList<>();

        //Revisar el estado de los clientes
        for (Usuario cliente : clientes) {

            //Agregar a la lista si no esta al día
            if (!estaAlDia(cliente)){
                morosos.add(cliente);
            }
        }

        return morosos;
    }

    //Preparar datos para reporte del cliente moroso
    public List<ReporteMoroso> generarReporteMorosos() {

        //Obtener la lista de clientes morosos
        List<Usuario> clientes = listarMorosos();

        //Crear la lista con los datos del reporte
        List<ReporteMoroso> reporte = new ArrayList<>();

        //Recorrer cada cliente moroso
        for (Usuario cliente : clientes) {

            //Busca el ultimo pago del cliente
            Optional<Pago> ultimo = ultimoPago(cliente);

            //Comprueba si el cliente tiene pagos registrados
            if (ultimo.isPresent()) {

                //Obtiene la fecha de vencimiento
                LocalDate vencimiento = ultimo.get().getFechaVencimiento();

                //Calcular los días de atraso 
                long dias = LocalDate.now().toEpochDay() - vencimiento.toEpochDay();

                //Agregar los datos al reporte
                reporte.add(new ReporteMoroso(cliente, vencimiento, dias));

            } else{

                //Si nunca pago se muestra que no tiene fecha ni dias atrasados
                reporte.add(new ReporteMoroso(cliente, null, null));
            }
        }

        //Devolver el reporte completo
        return reporte;
    }

   

    //Listar los clientes activos para registrar pago
    public List<Usuario> listarClientesActivos() {
        return usuarioRepo.findByRolAndActivoTrue("CLIENTE");
    }
    
    
}
