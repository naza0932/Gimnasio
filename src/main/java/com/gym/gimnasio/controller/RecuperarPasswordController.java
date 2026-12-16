/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: RecuperarPasswordController.java
 * Descripción: Controlador encargado de gestionar la recuperación de contraseñas de los usuarios.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.controller;

import com.gym.gimnasio.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador encargado de mostrar el formulario y procesar la recuperación
 * de contraseñas de los usuarios.
 */
@Controller
public class RecuperarPasswordController {

    //Servicio para trabajar con los usuarios
    private final UsuarioService service;

    /**
     * Constructor que recibe el servicio de usuarios.
     *
     * @param service servicio utilizado para gestionar los usuarios.
     */
    public RecuperarPasswordController(UsuarioService service){
        this.service = service;
    }

    /**
     * Muestra el formulario para recuperar la contraseña.
     *
     * @return nombre de la vista recuperar-password.
     */
    @GetMapping("/recuperar")
    public String mostrarFormulario(){
        return "recuperar-password";
    }

    /**
     * Procesa la solicitud de recuperación de contraseña.
     *
     * @param email correo electrónico del usuario.
     * @param cedula cédula del usuario.
     * @param password nueva contraseña.
     * @param confirmarPassword confirmación de la nueva contraseña.
     * @param model objeto utilizado para enviar mensajes a la vista.
     * @return nombre de la vista recuperar-password.
     */
    @PostMapping("/recuperar")
    public String recuperar(@RequestParam String email, @RequestParam String cedula, @RequestParam String password, @RequestParam String confirmarPassword, Model model){

        //comprobar que las dos contraseñas coincidan
        if (!password.equals(confirmarPassword)){
            model.addAttribute("error", "Las contraseñas no coinciden");
            return "recuperar-password";
        }

        try{
            //Solicitar al servicio que se actualice la contraseña
            service.recuperarPassword(email, cedula, password);

            //Mostrar mensaje cuando se actualice la contraseña
            model.addAttribute("mensaje", "Contraseña actualizada correctamente, ya puedes iniciar sesión");
        }catch (IllegalArgumentException e){
            //Mostrar error por si los datos no son correctos
            model.addAttribute("error", e.getMessage());
        }

        return "recuperar-password";
    }

    
}
