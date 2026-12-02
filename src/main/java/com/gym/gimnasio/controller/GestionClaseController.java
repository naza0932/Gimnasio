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

@Controller 
@RequestMapping("/clases")
public class GestionClaseController {

    private final ClaseService service;
    private final UsuarioService usuarioService;
    private final ReservaService reservaService;
    
    //Constructor para recibir los servicios
    public GestionClaseController(ClaseService service, UsuarioService usuarioService, ReservaService reservaService) {
        this.service = service;
        this.usuarioService = usuarioService;
        this.reservaService = reservaService;
    }

    //Listar clases
    @GetMapping 
    public String listar(Model model){
        List<Clase> clases = service.listar();
        //Se guarda la cantidad de cupos ocupados por la clase
        Map<Long, Integer> cuposOcupados = new HashMap<>();

        for (Clase clase : clases) {

            //Consulta solo reservas activas
            int ocupados = reservaService.listarActivasPorClase(clase).size();

            //Se guarda la cantidad de cupos ocupados
            cuposOcupados.put(clase.getId(), ocupados);
        }

        model.addAttribute("clases", clases);
        model.addAttribute("cuposOcupados", cuposOcupados);
        return "clases";
    }

    //Mostrar formulario para crear una clase
    @GetMapping("/nueva")
    public String nueva(Model model){
        model.addAttribute("clase", new Clase());
        model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
        model.addAttribute("modo", "crear");
        return "formulario-clase";
    }

    //Guardar una clase
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("clase") Clase clase, BindingResult errores, @RequestParam(required = false) Long entrenadorId, Model model, RedirectAttributes flash){

        if (errores.hasErrors()|| entrenadorId == null) {
            model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
            model.addAttribute("modo", "crear");
            return "formulario-clase";
        }

        try{
            clase.setEntrenador(usuarioService.buscarPorId(entrenadorId));
            service.crear(clase);

            flash.addFlashAttribute("mensaje", "Clase creada correctamente");
            return "redirect:/clases";

        }catch (IllegalArgumentException e){
            model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
            model.addAttribute("modo", "crear");
            model.addAttribute("error", e.getMessage());
            return "formulario-clase";

        }
    }

    //Mostrar formulario para poder editar las clases
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model){
        Clase clase = service.buscarPorId(id);

        model.addAttribute("clase", clase);
        model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
        model.addAttribute("modo", "editar");
        return "formulario-clase";
    }

    //Actualizar una clase
    @PostMapping("/{id}/actualizar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("clase") Clase clase, BindingResult errores, @RequestParam(required = false) Long entrenadorId, Model model, RedirectAttributes flash){

        if(errores.hasErrors() || entrenadorId == null ){
            clase.setId(id);
            model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
            model.addAttribute("modo", "editar");
            return "formulario-clase";
        }

        try{
            clase.setEntrenador(usuarioService.buscarPorId(entrenadorId));
            service.actualizar(id,clase);

            flash.addFlashAttribute("mensaje", "Clase actualiza correctamente");
            return "redirect:/clases";

        }catch (IllegalArgumentException e){
            clase.setId(id);
            model.addAttribute("entrenadores", usuarioService.listarEntrenadores());
            model.addAttribute("modo", "editar");
            model.addAttribute("error", e.getMessage());
            return "formulario-clase";
        }
    }

    //Cancelar una clase desde gestion de clases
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
