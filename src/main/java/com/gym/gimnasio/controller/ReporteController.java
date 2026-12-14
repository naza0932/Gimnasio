package com.gym.gimnasio.controller;

import com.gym.gimnasio.model.ReporteClase;
import com.gym.gimnasio.service.ClaseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

//Controlador para generar los reportes del gimnasio
@Controller
public class ReporteController {

    
    private final ClaseService claseService;

    //Constructor para recibir el servicio
    public ReporteController(ClaseService claseService) {
        this.claseService = claseService;
    }

    //Mostrar la pantalla del reporte de clases
    @GetMapping("/reportes/clases")
    public String mostrarReporte(Model model) {

        //Poner las fechas actuales como valores iniciales
        model.addAttribute("fechaInicio", LocalDate.now());
        model.addAttribute("fechaFin", LocalDate.now());

        return "reportes/reporte-clases";
    }

    //Gnerar el reporte según el rango de fecha seleccionado
    @PostMapping("/reportes/clases")
    public String generarReporte(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                                 Model model) {

       
        //Conservar las fechas seleccioandas
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);

        //Comprobar que la fecha inicial no sea posterior a la final
        if (fechaInicio.isAfter(fechaFin)) {
            model.addAttribute("error", "La fecha inicial no puede ser posterior a la fecha final");
            return "reportes/reporte-clases";
        }

        //Obtener los datos del reporte
        List<ReporteClase> reportes = claseService.generarReporte(fechaInicio, fechaFin);

        //Enviar los resultados a la pantalla
        model.addAttribute("reportes", reportes);


        return "reportes/reporte-clases";
    }

    
}