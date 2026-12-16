/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: ReservaController.java
 * Descripción: Gestiona el registro, cancelación, consulta y administración de reservas.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.controller;

import com.gym.gimnasio.model.Clase;
import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.service.ClaseService;
import com.gym.gimnasio.service.ReservaService;
import com.gym.gimnasio.service.UsuarioService;
import com.gym.gimnasio.model.EstadoReserva;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;

/**
 * Controlador encargado de gestionar las reservas de clases del gimnasio.
 * Permite registrar, cancelar y consultar las reservas de los clientes,
 * así como administrar las reservas desde el apartado del entrenador.
 */
@Controller 
@RequestMapping("/reservas")
public class ReservaController {

    //Servicios para gestionar las reservas, clases y usuarios
    private final ReservaService service;
    private final ClaseService claseService;
    private final UsuarioService usuarioService;

    /**
     * Constructor para recibir los servicios necesarios.
     *
     * @param service servicio para gestionar las reservas.
     * @param claseService servicio para consultar las clases.
     * @param usuarioService servicio para buscar usuarios.
     */
    public ReservaController(ReservaService service, ClaseService claseService, UsuarioService usuarioService) {
        this.service = service;
        this.claseService = claseService;
        this.usuarioService = usuarioService;
    }

    /**
     * Registra una reserva para el cliente que inició sesión.
     *
     * @param id identificador de la clase que se desea reservar.
     * @param authentication información del usuario que inició sesión.
     * @param flash objeto para mostrar mensajes después de redirigir.
     * @return redirección a la lista de clases.
     */
    @PostMapping("/guardar/{id}")
    public String guardar(@PathVariable Long id, Authentication authentication, RedirectAttributes flash) {

        try {
            //Buscar la clase seleccionada
            Clase clase = claseService.buscarPorId(id);

            //Obtener el cliente que inicio sesión
            Usuario cliente = usuarioService.buscarPorEmail(authentication.getName());

            //Crear la reserva para el cliente y la clase seleccionada
            service.crear(cliente, clase);

            //Mostrar el mensaje si la reserva se realizo correctamente
            flash.addFlashAttribute("mensaje", "Reserva realizada de manera exitosa!");

        }catch (IllegalArgumentException e) {

            //Mostrar el error por el cual no se pudo realizar la reserva
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/clases";

    }

    /**
     * Cancela una reserva realizada por el cliente que inició sesión.
     *
     * @param id identificador de la reserva que se desea cancelar.
     * @param authentication información del usuario que inició sesión.
     * @param flash objeto para mostrar mensajes después de redirigir.
     * @return redirección a las reservas del cliente.
     */
    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Authentication authentication, RedirectAttributes flash) {

        try{
            //Obtener el cliente que inicio sesión
            Usuario cliente = usuarioService.buscarPorEmail(authentication.getName());

            //Cancelar la reserva
            service.cancelarPorCliente(id, cliente);

            //Mostrar mensaje de confirmación
            flash.addFlashAttribute("mensaje", "Reserva cancelada correctamente!");

        }catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());

        }

        return "redirect:/reservas/mis-reservas";
    }

    /**
     * Permite al entrenador cancelar una reserva de cualquier cliente.
     *
     * @param id identificador de la reserva que se desea cancelar.
     * @param flash objeto para mostrar mensajes después de redirigir.
     * @return redirección al apartado de administración de reservas.
     */
    @PostMapping("/{id}/cancelar-entrenador")
    public String cancelarPorEntrenador(@PathVariable Long id, RedirectAttributes flash) {

        try{
            //Cancelar la reserva
            service.cancelarPorEntrenador(id);

            flash.addFlashAttribute("mensaje", "Reserva cancelada correctamente!");

        }catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/reservas/administrar";
    }

    /**
     * Muestra las reservas del cliente que inició sesión.
     *
     * @param authentication información del usuario que inició sesión.
     * @param model objeto para enviar las reservas a la vista.
     * @return nombre de la vista con las reservas del cliente.
     */
    @GetMapping("/mis-reservas")
    public String misReservas(Authentication authentication, Model model) {

        //Obtener el cliente que inicio sesión
        Usuario cliente = usuarioService.buscarPorEmail(authentication.getName());

        //Consultar todas las reservas del cliente
        model.addAttribute("reservas", service.listarPorCliente(cliente));
        return "mis-reservas";
    }

    /**
     * Muestra las reservas para que el entrenador pueda administrarlas.
     * Permite filtrar los resultados por clase, estado o ambos.
     *
     * @param claseId identificador de la clase seleccionada para filtrar.
     * @param estado estado de reserva seleccionado para filtrar.
     * @param model objeto para enviar los datos y filtros a la vista.
     * @return nombre de la vista de administración de reservas.
     */
    @GetMapping("/administrar")
    public String administrar(@RequestParam(required = false) Long claseId, @RequestParam(required = false) EstadoReserva estado, Model model) {

        //Consultar todas las clases para el filtro
        model.addAttribute("clases", claseService.listar());

        //Enviar los estados disponibles
        model.addAttribute("estados", EstadoReserva.values());

        //Guardar los filtros seleccionados 
        model.addAttribute("claseSeleccionada", claseId);
        model.addAttribute("estadoSeleccionado", estado);

        //Consultar las reservas segun los filtros seleccionados
        if (claseId != null && estado != null) {

            //Filtrar por clase y estado
            Clase clase = claseService.buscarPorId(claseId);
            model.addAttribute("reservas", service.listarPorClaseYEstado(clase, estado));

        } else if (claseId != null) {

            //Filtrar solamente por clase
            Clase clase = claseService.buscarPorId(claseId);
            model.addAttribute("reservas", service.listarPorClase(clase));

        } else if (estado != null) {

            //Filtrar solamente por estado
            model.addAttribute("reservas", service.listarPorEstado(estado));
        } else {

            //Consultar todas las reservas si no hay filtro
            model.addAttribute("reservas", service.listarTodas());
        }
       
        return "administrar-reservas";
    }
}
