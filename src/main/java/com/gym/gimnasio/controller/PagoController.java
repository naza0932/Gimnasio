package com.gym.gimnasio.controller;

import com.gym.gimnasio.model.Pago;
import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.service.PagoService;
import com.gym.gimnasio.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

//Controlador para gestionar los pagos
@Controller 
@RequestMapping("/pagos")
public class PagoController {

    //Servicios para trabajar con pagos y usuarios
    private final PagoService service;
    private final UsuarioService usuarioService;

    //Constructor para recibir los servicios
    public PagoController(PagoService service, UsuarioService usuarioService) {
        this.service = service;
        this.usuarioService = usuarioService;
    }

    //Mostrar formulario para registrar el pago
    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        //Enviar un pago vacio al formulario
        model.addAttribute("pago", new Pago());

        //Enviar la lista de clientes activos
        model.addAttribute("clientes", service.listarClientesActivos());
        return "formulario-pago";
    }

    //Guardar el nuevo pago
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("pago") Pago pago, BindingResult errores, @RequestParam(required = false) Long clienteId, Model model, RedirectAttributes flash) {

        //Comprobar si se selecciono un cliente 
        if (clienteId == null) {
            model.addAttribute("error", "Debe seleccionar un cliente");
            model.addAttribute("clientes", service.listarClientesActivos());
            return "formulario-pago";
        }

        //Comprobar errores en los datos ingresados
        if (errores.hasErrors()) {
            model.addAttribute("error", "Revise los datos ingresados");
            model.addAttribute("clientes", service.listarClientesActivos());
            return "formulario-pago";
        }

        try{

            //Buscar el cliente seleccionado
            Usuario cliente = usuarioService.buscarPorId(clienteId);
         
            //Asignar el cliente al pago
            pago.setCliente(cliente);

            //Registrar el pago
            service.crear(pago);

            //Mostrar mensaje de exito si no hay errores
            flash.addFlashAttribute("mensaje", "El pago se registro correctamente");
            return "redirect:/pagos/nuevo";

        }catch (IllegalArgumentException e) {

            //Mostrar error en el formulario
            model.addAttribute("error", e.getMessage());
            model.addAttribute("clientes", service.listarClientesActivos());
            return "formulario-pago";
            
        }
       
    }

    //Mostrar la lista de clientes morosos
    @GetMapping("/morosos")
    public String morosos(Model model) {

        //Enviar los datos del reporte de clientes morosos
        model.addAttribute("reporte", service.generarReporteMorosos());
        return "morosos"; 
    }

    //Mostrar el historial y estado de membresia del cliente
    @GetMapping("/mi-membresia")
    public String miMembresia(Authentication auth, Model model) {

        //Buscar el usuario que inicio sesión
        Usuario cliente = usuarioService.buscarPorEmail(auth.getName());

        //Enviar el historial de pagos
        model.addAttribute("pagos", service.listarPorCliente(cliente));

        //Enviar el estado de la membresia 
        model.addAttribute("estaAlDia", service.estaAlDia(cliente));
        return "mi-membresia"; 
    }


    
}
