/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: UsuarioController.java
 * Descripción: Gestiona el registro de nuevos usuarios en el sistema.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.controller;

import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador encargado de gestionar el registro de nuevos usuarios.
 * Recibe los datos del formulario y utiliza el servicio para guardar
 * la información del usuario.
 */
@Controller 
@RequestMapping("/registro")
public class UsuarioController {

    //Realizar las operaciones con los usuarios
    private final UsuarioService service;

    /**
     * Constructor para recibir el servicio necesario.
     *
     * @param service servicio para registrar y gestionar usuarios.
     */
    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    /**
     * Muestra el formulario para registrar un nuevo usuario.
     *
     * @param model objeto para enviar información al formulario.
     * @return nombre de la vista de registro.
     */
    @GetMapping
    public String mostrarFormulario(Model model) {

        //Crear usuario vacío para llenar el formulario
        model.addAttribute("usuario", new Usuario());

        //Mostrar la página de registro
        return "registro";
    }

    /**
     * Guarda un nuevo usuario después de validar los datos ingresados.
     *
     * @param usuario información del usuario recibida del formulario.
     * @param errores resultado de las validaciones del formulario.
     * @param model objeto para enviar información a la vista.
     * @param flash objeto para mostrar mensajes después de redirigir.
     * @return redirección al login si el registro es exitoso o la vista si hay errores.
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult errores, Model model, RedirectAttributes flash) {

        //Comprobar errores en los datos ingresados
        if (errores.hasErrors()) {
            return "registro";
        }

        //Darle el rol de CLIENTE al usuario que se registro
        usuario.setRol("CLIENTE");
        try{

            //Guardar el usuario mediante el servicio
            service.crear(usuario);
            //Mostrar mensaje de registro exito
            flash.addFlashAttribute("mensaje", "Usuario registrado correctamente");

            //Redirigir al login
            return "redirect:/login";

        }catch (IllegalArgumentException e) {

            //Mostrar error si el correo o la cédula ya existen
            model.addAttribute("error", e.getMessage());
            return "registro";
            
        }
       
    }

    
}
