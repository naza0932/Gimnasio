/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: PagoController.java
 * Descripción: Gestiona el registro de pagos, la consulta de clientes morosos y el historial de membresías.
 * Fecha: 16/12/2026
 */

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

/**
 * Controlador encargado de recibir las solicitudes relacionadas con los pagos
 * y mostrar la información correspondiente en las vistas.
 */
@Controller 
@RequestMapping("/pagos")
public class PagoController {

    //Servicios para trabajar con pagos y usuarios
    private final PagoService service;
    private final UsuarioService usuarioService;

    /**
     * Constructor para recibir los servicios necesarios.
     *
     * @param service servicio para registrar y consultar pagos.
     * @param usuarioService servicio para buscar usuarios.
     */
    public PagoController(PagoService service, UsuarioService usuarioService) {
        this.service = service;
        this.usuarioService = usuarioService;
    }

    /**
     * Muestra el formulario para registrar un nuevo pago.
     *
     * @param model objeto para enviar información al formulario.
     * @return nombre de la vista del formulario de pago.
     */
    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        //Enviar un pago vacio al formulario
        model.addAttribute("pago", new Pago());

        //Enviar la lista de clientes activos
        model.addAttribute("clientes", service.listarClientesActivos());
        return "formulario-pago";
    }

    /**
     * Guarda un nuevo pago después de validar los datos ingresados.
     *
     * @param pago información del pago recibido del formulario.
     * @param errores resultado de las validaciones del formulario.
     * @param clienteId identificador del cliente seleccionado.
     * @param model objeto para enviar información a la vista.
     * @param flash objeto para mostrar mensajes después de redirigir.
     * @return redirección al formulario si el pago se guarda o la vista si hay errores.
     */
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

    /**
     * Muestra la lista de clientes morosos.
     *
     * @param model objeto para enviar los datos del reporte a la vista.
     * @return nombre de la vista de clientes morosos.
     */
    @GetMapping("/morosos")
    public String morosos(Model model) {

        //Enviar los datos del reporte de clientes morosos
        model.addAttribute("reporte", service.generarReporteMorosos());
        return "morosos"; 
    }

    /**
     * Muestra el historial de pagos y el estado de la membresía del cliente que inició sesión.
     *
     * @param auth información del usuario que inició sesión.
     * @param model objeto para enviar la información a la vista.
     * @return nombre de la vista de la membresía.
     */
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
