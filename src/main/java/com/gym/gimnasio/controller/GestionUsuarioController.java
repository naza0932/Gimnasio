/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: GestionUsuarioController.java
 * Descripción: Gestiona la consulta, registro y edición de usuarios del sistema.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.controller;

import com.gym.gimnasio.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import com.gym.gimnasio.model.Usuario;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador encargado de gestionar los usuarios del sistema.
 * Permite consultar, agregar y editar usuarios desde el apartado
 * de administración del entrenador.
 */
@Controller
@RequestMapping("/usuarios")
public class GestionUsuarioController {

    //Servicio para poder realizar operaciones con los usuarios
    private final UsuarioService service;

    /**
     * Constructor para recibir el servicio necesario.
     *
     * @param service servicio para consultar y gestionar usuarios.
     */
    public GestionUsuarioController(UsuarioService service) {
        this.service = service;
    }

    /**
     * Muestra la lista de usuarios registrados y permite buscarlos.
     *
     * @param q texto opcional para buscar usuarios.
     * @param model objeto para enviar información a la vista.
     * @return nombre de la vista con la lista de usuarios.
     */
    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {

        //Obtener los usuarios según la busqueda
        model.addAttribute("usuarios", service.listar(q));

        //Mantener el texto escrito en el buscador
        model.addAttribute("q", q);

        //Mostrar la página con la lista de usuarios
        return "usuarios";
    }

    /**
     * Muestra el formulario para agregar un nuevo usuario.
     *
     * @param model objeto para enviar información al formulario.
     * @return nombre de la vista para agregar usuarios.
     */
    @GetMapping("/nuevo")
    public String nuevo(Model model){

        //Enviar el usuario al formulario
        model.addAttribute("usuario", new Usuario());

        //Mostrar el formulario de registro
        return "nuevo-usuario";
    }

    /**
     * Guarda un nuevo usuario después de validar sus datos.
     *
     * @param usuario información del usuario recibida del formulario.
     * @param errores resultado de las validaciones del formulario.
     * @param model objeto para enviar información a la vista.
     * @param flash objeto para mostrar mensajes después de redirigir.
     * @return redirección a la lista de usuarios o vista del formulario si hay errores.
     */
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult errores, Model model, RedirectAttributes flash){

        //Comprobar errores en los datos ingresados
        if (errores.hasErrors()) {
            return "nuevo-usuario";
        }

        //Comprobar que el rol sea válido
        if (usuario.getRol() == null || (!usuario.getRol().equals("CLIENTE") && !usuario.getRol().equals("ENTRENADOR"))){
            model.addAttribute("error", "El rol seleccionado no es válido");
            return "nuevo-usuario";
        }

        try{
            //Guardar el usuario mediante el servicio
            service.crear(usuario);

            flash.addFlashAttribute("mensaje", "Usuario agregado correctamente");

            return "redirect:/usuarios";
        }catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "nuevo-usuario";
        }
    }

    /**
     * Muestra el formulario con los datos del usuario que se desea editar.
     *
     * @param id identificador del usuario que se desea editar.
     * @param model objeto para enviar información al formulario.
     * @return nombre de la vista de edición de usuarios.
     */
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model){

        //Buscar el usuario que se quiere editar
        Usuario u = service.buscarPorId(id);

        //Dejar la contraseña vacia así no se muestra la cifrada
        u.setPassword("");

        //Enviar el usuario al formulario
        model.addAttribute("usuario", u);

        //Mostrar el formulario de edición
        return "editar-usuario";
    }  
    
    /**
     * Guarda los cambios realizados en los datos de un usuario.
     *
     * @param id identificador del usuario que se desea actualizar.
     * @param usuario nuevos datos recibidos del formulario.
     * @param errores resultado de las validaciones del formulario.
     * @param model objeto para enviar información a la vista.
     * @param flash objeto para mostrar mensajes después de redirigir.
     * @return redirección a la lista de usuarios o vista de edición si hay errores.
     */
    @PostMapping("/{id}/actualizar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("usuario") Usuario usuario, BindingResult errores, Model model, RedirectAttributes flash){

        //Comprobar si hay errores en los datos
        if (errores.hasErrors()){
            return "editar-usuario";

        }

        try {
        //Actualizar el usuario
        service.actualizar(id, usuario);

        //Mostrar mensaje de confirmación
        flash.addFlashAttribute("mensaje", "Usuario actualizado correctamente");

        return "redirect:/usuarios";

    } catch (IllegalArgumentException e) {
        model.addAttribute("error", e.getMessage());
        return "editar-usuario";
    }
            
    }
    
    
}
