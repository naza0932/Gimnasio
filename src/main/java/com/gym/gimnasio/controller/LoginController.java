/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: LoginController.java
 * Descripción: Controlador encargado de mostrar el inicio de sesión y la página principal.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador encargado de mostrar las vistas de inicio de sesión
 * y la página principal del gimnasio.
 */
@Controller
public class LoginController {

    /**
     * Muestra el formulario para iniciar sesión.
     *
     * @return nombre de la vista de inicio de sesión
     */
    @GetMapping("/login")
    public String login(){

        //Mostrar la vista login
        return "login";
    }

    /**
     * Redirige la página principal hacia la ruta de inicio.
     *
     * @return redirección a la página principal del gimnasio
     */
    @GetMapping("/")
    public String inicio(){

        //Envia al usuario a la ruta /inicio
        return "redirect:/inicio";
    }  

    /**
     * Muestra la página principal del gimnasio.
     *
     * @return nombre de la vista principal
     */
    @GetMapping("/inicio")
    public String mostrarInicio(){

        //Mostrar la vista de inicio
        return "inicio";
    }
}
