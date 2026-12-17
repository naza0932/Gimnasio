/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: GestionClaseController.java
 * Descripción: Controlador encargado de gestionar las clases del gimnasio.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.controller;

import com.gym.gimnasio.model.Clase;
import com.gym.gimnasio.service.ClaseService;
import com.gym.gimnasio.service.UsuarioService;
import com.gym.gimnasio.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Controlador encargado de mostrar, crear, editar y cancelar clases.
 * También obtiene la cantidad de cupos ocupados en cada clase.
 */
@Controller 
@RequestMapping("/clases")
public class GestionClaseController {

    private final ClaseService service;
    private final UsuarioService usuarioService;
    private final ReservaService reservaService;
    
    /**
     * Constructor que recibe los servicios necesarios para gestionar las clases,
     * los entrenadores y las reservas.
     *
     * @param service servicio para trabajar con las clases
     * @param usuarioService servicio para consultar los entrenadores
     * @param reservaService servicio para consultar las reservas
     */
    public GestionClaseController(ClaseService service, UsuarioService usuarioService, ReservaService reservaService) {
        this.service = service;
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
    }

    /**
     * Muestra la lista de clases y la cantidad de cupos ocupados en cada una.
     *
     * @param model permite enviar información a la vista
     * @return nombre de la vista de clases
     */
    @GetMapping 
    public String listar(Model model){

        //Obtener todas las clases registradas
        List<Clase> clases = service.listar();
        //Se guarda la cantidad de cupos ocupados por la clase
        Map<Long, Integer> cuposOcupados = new HashMap<>();

        //Recorrer las clases para consultar sus reservas activas
        for (Clase clase : clases) {

            //Consulta solo reservas activas
            int ocupados = reservaService.listarActivasPorClase(clase).size();

            //Se guarda la cantidad de cupos ocupados usando ID de la clase
            cuposOcupados.put(clase.getId(), ocupados);
        }

        //Enviar la lista de clases y mapa de cupos ocupados a la vista
        model.addAttribute("clases", clases);
        model.addAttribute("cuposOcupados", cuposOcupados);
        return "clases";
    }

    /**
     * Muestra el formulario para registrar una nueva clase.
     *
     * @param model permite enviar información a la vista
     * @return nombre del formulario de clases
     */
    @GetMapping("/nueva")
    public String nueva(Model model){

        //Crear objeto vacio para llenar el formulario de clase
        model.addAttribute("clase", new Clase());
        //Obtener la lista de entrenadores 
        model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
        //Indicar que el formulario se utiliza para crear una clase
        model.addAttribute("modo", "crear");
        return "formulario-clase";
    }

    /**
     * Recibe los datos del formulario y registra una nueva clase.
     *
     * @param clase objeto con los datos ingresados de la clase
     * @param errores contiene los errores de validación
     * @param entrenadorId identificador del entrenador seleccionado
     * @param model permite enviar información a la vista
     * @param flash permite enviar mensajes después de una redirección
     * @return formulario si hay errores o redirección a la lista de clases
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("clase") Clase clase, BindingResult errores, @RequestParam(required = false) Long entrenadorId, Model model, RedirectAttributes flash){

        //Comprobar que los datos sean válidos y se haya seleccionado un entrenador
        if (errores.hasErrors()|| entrenadorId == null) {
            //Volver a cargar los entrenadores y mantener el formulario 
            model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
            model.addAttribute("modo", "crear");
            return "formulario-clase";
        }

        try{
            //Buscar el entrenador seleccionado y asignarlo a la clase
            clase.setEntrenador(usuarioService.buscarPorId(entrenadorId));
            service.crear(clase);

            //Enviar mensaje de confirmación
            flash.addFlashAttribute("mensaje", "Clase creada correctamente");
            return "redirect:/clases";

        }catch (IllegalArgumentException e){
            //Si ocurre un error mostrar el mensaje correspondiente y volver a mostrar el formulario
            model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
            model.addAttribute("modo", "crear");
            model.addAttribute("error", e.getMessage());
            return "formulario-clase";

        }
    }

    /**
     * Busca una clase y muestra sus datos en el formulario de edición.
     *
     * @param id identificador de la clase que se desea editar
     * @param model permite enviar información a la vista
     * @return nombre del formulario de clases
     */
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model){

        //Buscar la clase que se va a editar
        Clase clase = service.buscarPorId(id);

        //Enviar los datos de la clase al formulario
        model.addAttribute("clase", clase);
        //Cargar la lista de entrenadores disponibles
        model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
        //Indicar que el formulario que se utilizara es para editar clases
        model.addAttribute("modo", "editar");
        return "formulario-clase";
    }

    /**
     * Recibe los datos del formulario y actualiza una clase existente.
     *
     * @param id identificador de la clase que se desea actualizar
     * @param clase objeto con los nuevos datos de la clase
     * @param errores contiene los errores de validación
     * @param entrenadorId identificador del entrenador seleccionado
     * @param model permite enviar información a la vista
     * @param flash permite enviar mensajes después de una redirección
     * @return formulario si hay errores o redirección a la lista de clases
     */
    @PostMapping("/{id}/actualizar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("clase") Clase clase, BindingResult errores, @RequestParam(required = false) Long entrenadorId, Model model, RedirectAttributes flash){

        //Comprobar que los datos sean válidos y se haya seleccionado un entrenador
        if(errores.hasErrors() || entrenadorId == null ){

            //Conservar el ID de la clase para mantener los datos del formulario
            clase.setId(id);

            //Volver a cargar los entrenadores y mantener el formulario en modo de edición
            model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
            model.addAttribute("modo", "editar");
            return "formulario-clase";
        }

        try{

            //Buscar el entrenador seleccionado y asignarlo a la clase
            clase.setEntrenador(usuarioService.buscarPorId(entrenadorId));
            service.actualizar(id,clase);

            //Enviar mensaje de confirmación
            flash.addFlashAttribute("mensaje", "Clase actualizada correctamente");
            return "redirect:/clases";

        }catch (IllegalArgumentException e){

            //Conservar el ID y mostrar nuevamente el formulario con mensaje de error
            clase.setId(id);
            model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
            model.addAttribute("modo", "editar");
            model.addAttribute("error", e.getMessage());
            return "formulario-clase";
        }
    }

    /**
     * Cancela una clase y sus reservas activas.
     *
     * @param id identificador de la clase que se desea cancelar
     * @param flash permite enviar mensajes después de una redirección
     * @return redirección a la lista de clases
     */
    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes flash){
        try{

            //Cancelar la clase y reservas activas de esa clase
            service.cancelar(id);
            flash.addFlashAttribute("mensaje", "La clase y sus reservas activas fueron canceladas correctamente");

        }catch (IllegalArgumentException e){

            //Mostrar mensaje por si ocurre algun error
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clases";
    }



}
