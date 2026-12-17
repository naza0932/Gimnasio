/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: ReporteController.java
 * Descripción: Controla la consulta y descarga de los reportes del gimnasio.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.controller;

import com.gym.gimnasio.model.ReporteClase;
import com.gym.gimnasio.model.ReporteMoroso;
import com.gym.gimnasio.service.ClaseService;
import com.gym.gimnasio.service.PagoService;
import com.gym.gimnasio.service.ReporteExcelService;
import com.gym.gimnasio.service.ReportePdfService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador encargado de gestionar la consulta y descarga
 * de los reportes de clases y clientes morosos.
 */
@Controller
public class ReporteController {

    //Servicios necesarios para consultar y generar los reportes
    private final ClaseService claseService;
    private final PagoService pagoService;
    private final ReporteExcelService reporteExcelService;
    private final ReportePdfService reportePdfService;

    /**
     * Constructor para recibir los servicios necesarios
     * para consultar y generar los reportes.
     *
     * @param claseService servicio encargado de obtener los datos de las clases.
     * @param pagoService servicio encargado de obtener los datos de los clientes morosos.
     * @param reporteExcelService servicio encargado de generar los archivos Excel.
     * @param reportePdfService servicio encargado de generar los archivos PDF.
     */
    public ReporteController(ClaseService claseService, PagoService pagoService, ReporteExcelService reporteExcelService, ReportePdfService reportePdfService) {
        this.claseService = claseService;
        this.pagoService = pagoService;
        this.reporteExcelService = reporteExcelService;
        this.reportePdfService = reportePdfService;
    }

    /**
     * Mostrar la pantalla del reporte de clases.
     *
     * @param model permite enviar las fechas iniciales a la pantalla.
     * @return nombre de la vista del reporte de clases.
     */
    @GetMapping("/reportes/clases")
    public String mostrarReporte(Model model) {

        //Poner las fechas actuales como valores iniciales
        model.addAttribute("fechaInicio", LocalDate.now());
        model.addAttribute("fechaFin", LocalDate.now());

        return "reportes/reporte-clases";
    }

    /**
     * Generar el reporte de clases según el rango de fechas seleccionado.
     *
     * @param fechaInicio fecha inicial del reporte.
     * @param fechaFin fecha final del reporte.
     * @param model permite enviar los resultados y mensajes a la pantalla.
     * @return nombre de la vista del reporte de clases.
     */
    @PostMapping("/reportes/clases")
    public String generarReporte(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                                 Model model) {

       
        //Conservar las fechas seleccionadas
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

    /**
     * Generar y descargar el reporte de clases en formato Excel.
     *
     * @param fechaInicio fecha inicial del reporte.
     * @param fechaFin fecha final del reporte.
     * @param response permite enviar el archivo Excel al navegador.
     * @throws IOException si ocurre un error al generar o descargar el archivo.
     */
    @GetMapping("/reportes/clases/excel")
    public void descargarExcel(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                               HttpServletResponse response) throws IOException {

        //Comprobar que el rango de fechas sea correcto
        if (fechaInicio.isAfter(fechaFin)) {
            response.sendError(400, "El rango de fechas no es válido");
            return;
        }

        //Obtener los datos del reporte
        List<ReporteClase> reportes = claseService.generarReporte(fechaInicio, fechaFin);

        //Solicitar al servicio que genere el archivo Excel
        byte[] archivo = reporteExcelService.generarExcel(reportes);

        //Indicar que se descarga un archivo Excel
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=reporte-clases.xlsx");

        //Enviar el archivo Excel al navegador
        response.getOutputStream().write(archivo);
    
    }

    /**
     * Generar y descargar el reporte de clases en formato PDF.
     *
     * @param fechaInicio fecha inicial del reporte.
     * @param fechaFin fecha final del reporte.
     * @param response permite enviar el archivo PDF al navegador.
     * @throws IOException si ocurre un error al generar o descargar el archivo.
     */
    @GetMapping("/reportes/clases/pdf")
    public void descargarPDF(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                             HttpServletResponse response) throws IOException {

        //Comprobar que el rango de fechas sea correcto
        if (fechaInicio.isAfter(fechaFin)) {
            response.sendError(400, "El rango de fechas no es válido");
            return;
        }

        //Obtener los datos del reporte
        List<ReporteClase> reportes = claseService.generarReporte(fechaInicio, fechaFin);

        //Solicitar al servicio que genere el archivo PDF
        byte[] archivo = reportePdfService.generarPDFClases(reportes, fechaInicio, fechaFin);

        //Indicar que se descarga un archivo PDF
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=reporte-clases.pdf");

        //Enviar el archivo PDF al navegador
        response.getOutputStream().write(archivo);
    }

    /**
     * Generar y descargar el reporte de clientes morosos en formato Excel.
     *
     * @param response permite enviar el archivo Excel al navegador.
     * @throws IOException si ocurre un error al generar o descargar el archivo.
     */
    @GetMapping("/reportes/morosos/excel")
    public void descargarExcelMorosos(HttpServletResponse response) throws IOException {

        //Obtener los datos de los clientes que estan morosos
        List<ReporteMoroso> reportes = pagoService.generarReporteMorosos();

        //Solicitar al servicio que genere el archivo Excel
        byte[] archivo = reporteExcelService.generarExcelMorosos(reportes);

        //Indicar que se descarga un archivo Excel
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=reporte-morosos.xlsx");

        //Enviar el archivo Excel al navegador
        response.getOutputStream().write(archivo);
    }

    
}