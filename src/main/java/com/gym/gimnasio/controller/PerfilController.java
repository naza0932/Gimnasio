/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: PerfilController.java
 * Descripción: Controlador encargado de mostrar y actualizar el perfil del cliente.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.controller;

import com.gym.gimnasio.model.Usuario;
import com.gym.gimnasio.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador encargado de consultar y actualizar los datos del perfil del cliente.
 */
@Controller
public class PerfilController {

    private final UsuarioService service;

    /**
     * Constructor que recibe el servicio para trabajar con los usuarios.
     *
     * @param service servicio encargado de gestionar los usuarios
     */
    public PerfilController(UsuarioService service) {
        this.service = service;
    }

    /**
     * Busca al cliente que inició sesión y muestra sus datos.
     *
     * @param authentication contiene la información del usuario autenticado
     * @param model permite enviar información a la vista
     * @return nombre de la vista del perfil
     */
    @GetMapping("/mi-perfil")
    public String mostrarPerfil(Authentication authentication, Model model) {

        //Buscar al cliente que inicio sesión
        Usuario usuario = service.buscarPorEmail(authentication.getName());

        //Dejar la contraseña vacía
        usuario.setPassword("");

        //Enviar los datos del usuario a la vista
        model.addAttribute("usuario", usuario);

        return "mi-perfil";
    }    

    /**
     * Recibe los datos del formulario y actualiza el perfil del cliente.
     *
     * @param usuario objeto con los datos ingresados en el formulario
     * @param errores contiene los errores de validación
     * @param authentication permite identificar al usuario que inició sesión
     * @param model permite enviar información a la vista
     * @param flash permite enviar mensajes después de una redirección
     * @return formulario si hay errores o redirección al perfil actualizado
     */
    @PostMapping("/mi-perfil/actualizar")
    public String actualizarPerfil(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult errores, Authentication authentication, Model model, RedirectAttributes flash) {

        //Buscar al cliente que inicio sesión
        Usuario existente = service.buscarPorEmail(authentication.getName());

        //Si hay errores de validación se muestra el formulario de nuevo
        if(errores.hasErrors()) {

            //Mantener el correo original y volver a mostrar el formulario
            usuario.setEmail(existente.getEmail());
            model.addAttribute("usuario", usuario);
            return "mi-perfil";
        }

        try {

            //Actualizar los datos del perfil
            service.actualizarPerfil(existente.getId(), usuario);

            flash.addFlashAttribute("mensaje", "Perfil actualizado correctamente");

            return "redirect:/mi-perfil";

        }catch (IllegalArgumentException e) {

            //Mantener el correo original y mostrar el mensaje de error
            usuario.setEmail(existente.getEmail());
            model.addAttribute("usuario", usuario);
            model.addAttribute("error", e.getMessage());
            return "mi-perfil";
        }
    }
}
