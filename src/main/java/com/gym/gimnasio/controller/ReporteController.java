package com.gym.gimnasio.controller;

import com.gym.gimnasio.model.ReporteClase;
import com.gym.gimnasio.service.ClaseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.format.annotation.DateTimeFormat;
//Librerías para crear archivos excel
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//Librerías para descargar el archivo excel
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
//Librerias para crear los archivos pdf
import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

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

    //Descargar el reporte de clases en un archivo excel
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

        //Crear el archivo excel
        Workbook libro = new XSSFWorkbook();

        //Crear una hoja dentro del archivo
        Sheet hoja = libro.createSheet("Reporte de Clases");

        //Crear la primera fila para los encabezados
        Row encabezado = hoja.createRow(0);

        //Agregar titulos de las columnas
        String[] titulos = {"Clase", "Tipo", "Entrenador", "Fecha", "Hora inicio", "Hora fin", 
            "Capacidad", "Matriculados", "Cancelaciones", "Clientes matriculados"
        };

        //Escribir los encabezados en excel
        for(int i = 0; i < titulos.length; i++) {
            encabezado.createCell(i).setCellValue(titulos[i]);
        }

        //Comenzar en la segunda fila para agregar los datos
        int numeroFila = 1;

        //Recorrer los resultados del reporte
        for (ReporteClase reporte : reportes) {

            //Crear una nueva fila
            Row fila = hoja.createRow(numeroFila);

            //Agregar los datos de la clase
            fila.createCell(0).setCellValue(reporte.getClase().getNombre());
            fila.createCell(1).setCellValue(reporte.getClase().getTipo());
            fila.createCell(2).setCellValue(reporte.getClase().getEntrenador().getNombre());
            fila.createCell(3).setCellValue(reporte.getClase().getFecha().toString());
            fila.createCell(4).setCellValue(reporte.getClase().getHoraInicio().toString());
            fila.createCell(5).setCellValue(reporte.getClase().getHoraFin().toString());
            fila.createCell(6).setCellValue(reporte.getClase().getCapacidad());
            fila.createCell(7).setCellValue(reporte.getMatriculados());
            fila.createCell(8).setCellValue(reporte.getCancelaciones());

            //Preprar la lista de clientes matriculados
            String clientes = "";

            //Recorrer los clientes de la clase
            for (int i = 0; i < reporte.getClientesMatriculados().size(); i++) {
                clientes += reporte.getClientesMatriculados().get(i).getNombre()
                + "- Cedula:"
                + reporte.getClientesMatriculados().get(i).getCedula();

                //Se separe los clientes cuando hay mas de uno
                if (i < reporte.getClientesMatriculados().size() - 1) {
                    clientes += ", ";
                }

            }
            //Se agrega los clientes a la ultima columna
            fila.createCell(9).setCellValue(clientes);

            numeroFila++;
        }

        //Se ajusta el ancho de las columnas
        for (int i = 0; i < titulos.length; i++) {
            hoja.autoSizeColumn(i);
        }

        //Indicar que se descarga el archivo excel
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=reporte-clases.xlsx");

        //Enviar el archivo excel al navegador
        libro.write(response.getOutputStream());

        //Cerrar el archivo
        libro.close();

    }

    //Descargar el reporte de clases en un archivo pdf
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

        //Crear el documento PDF en orientación horizontal
        Document documento = new Document(PageSize.A4.rotate());

        try {

            //Preparar el archivo pdf para descargar
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=reporte-clases.pdf");

            //Crear el archivo pdf
            PdfWriter.getInstance(documento, response.getOutputStream());

            //Abrir el documento
            documento.open();

            //Se agrega el titulo del reporte
            documento.add(new Paragraph("Reporte de Clases del gimnasio"));
            documento.add(new Paragraph("Periodo: " + fechaInicio + " al " + fechaFin));
            documento.add(new Paragraph(" ")); //Esapcio en blanco

            //Crear tabla con las columnas del reporte
            PdfPTable tabla = new PdfPTable(10);

            //Se ajusta la tabla con el ancho de la pagina
            tabla.setWidthPercentage(100);

            //Se define el espacio que tendra cada columna
            tabla.setWidths(new float[]{1.2f, 1f, 1.8f, 1.2f, 1f, 1f, 0.8f, 1f, 1f, 2.8f});

            //Se agrega los encabezados
            tabla.addCell("Clase");
            tabla.addCell("Tipo");
            tabla.addCell("Entrenador");
            tabla.addCell("Fecha");
            tabla.addCell("Hora inicio");
            tabla.addCell("Hora fin");
            tabla.addCell("Capacidad");
            tabla.addCell("Matriculados");
            tabla.addCell("Cancelaciones");
            tabla.addCell("Clientes matriculados");

            //Recorre las clases del reporte
            for (ReporteClase reporte : reportes) {

                //Agregar los datos de la clase
                tabla.addCell(reporte.getClase().getNombre());
                tabla.addCell(reporte.getClase().getTipo());
                tabla.addCell(reporte.getClase().getEntrenador().getNombre());
                tabla.addCell(reporte.getClase().getFecha().toString());
                tabla.addCell(reporte.getClase().getHoraInicio().toString());
                tabla.addCell(reporte.getClase().getHoraFin().toString());
                tabla.addCell(String.valueOf(reporte.getClase().getCapacidad()));
                tabla.addCell(String.valueOf(reporte.getMatriculados()));
                tabla.addCell(String.valueOf(reporte.getCancelaciones()));

                //Preprar la lista de clientes matriculados
                String clientes = "";

                //Recorrer los clientes de la clase
                for (int i = 0; i < reporte.getClientesMatriculados().size(); i++) {
                    clientes += reporte.getClientesMatriculados().get(i).getNombre()
                    + "- Cedula:"
                    + reporte.getClientesMatriculados().get(i).getCedula();

                    //Se separe los clientes cuando hay mas de uno
                    if (i < reporte.getClientesMatriculados().size() - 1) {
                        clientes += ", ";
                    }

                }
                //Se agrega los clientes a la ultima columna
                tabla.addCell(clientes);
            }

            //Agregar la tabla al documento
            documento.add(tabla);

        }catch (DocumentException e){

            //Mostrar un error si no se puede crear el pdf
            throw new IOException("Error al generar el archivo PDF", e);
        }finally{
            
            //Cerrar el documento
            documento.close();
        }
    }
      

}