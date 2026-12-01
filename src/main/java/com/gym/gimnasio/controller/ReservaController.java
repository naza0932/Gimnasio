package com.gym.gimnasio.controller;

import com.gym.gimnasio.model.Clase;
import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.service.ClaseService;
import com.gym.gimnasio.service.ReservaService;
import com.gym.gimnasio.service.UsuarioService;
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
}
