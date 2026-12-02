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

@Controller 
@RequestMapping("/reservas")
public class ReservaController {
    
    private final ReservaService service;
    private final ClaseService claseService;
    private final UsuarioService usuarioService;

    //Constructor para recibir servicios
    public ReservaController(ReservaService service, ClaseService claseService, UsuarioService usuarioService) {
        this.service = service;
        this.claseService = claseService;
        this.usuarioService = usuarioService;
    }

    //Registrar una reserva
    @PostMapping("/guardar/{id}")
    public String guardar(@PathVariable Long id, Authentication authentication, RedirectAttributes flash) {

        try {
            Clase clase = claseService.buscarPorId(id);
            Usuario cliente = usuarioService.buscarPorEmail(authentication.getName());

            service.crear(cliente, clase);

            flash.addFlashAttribute("mensaje", "Reserva realizada de manera exitosa!");

        }catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/clases";

    }

    //Cancelar una reserva realizada por el cliente
    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Authentication authentication, RedirectAttributes flash) {

        try{
            //Obtener el cliente que inicio sesión
            Usuario cliente = usuarioService.buscarPorEmail(authentication.getName());

            //Cancelar la reserva
            service.cancelarPorCliente(id, cliente);

            flash.addFlashAttribute("mensaje", "Reserva cancelada correctamente!");

        }catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());

        }

        return "redirect:/reservas/mis-reservas";
    }

    //El entrenador puede cancelar una reserva de un cliente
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

    //Consultar las reservas del cliente
    @GetMapping("/mis-reservas")
    public String misReservas(Authentication authentication, Model model) {

        //Obtener el cliente que inicio sesión
        Usuario cliente = usuarioService.buscarPorEmail(authentication.getName());

        //Consultar todas las reservas del cliente
        model.addAttribute("reservas", service.listarPorCliente(cliente));
        return "mis-reservas";
    }

    //Mostrar al ENTRENADOR el apartado de administración de reservas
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
