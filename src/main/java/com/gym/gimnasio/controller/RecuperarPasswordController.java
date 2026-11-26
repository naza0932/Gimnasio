package com.gym.gimnasio.controller;

import com.gym.gimnasio.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

//Controlador para recuperacion de contraseña
@Controller
public class RecuperarPasswordController {

    //Servicio para trabajar con los usuarios
    private final UsuarioService service;

    //Constructor para recibir el servicio
    public RecuperarPasswordController(UsuarioService service){
        this.service = service;
    }

    //Mostrar el formulario de recuperación
    @GetMapping("/recuperar")
    public String mostrarFormulario(){
        return "recuperar-password";
    }

    //Procesar la recuperación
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
