/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: ReportePdfService.java
 * Descripción: Se encarga de generar el archivo PDF del reporte de clases.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.service;

import com.gym.gimnasio.model.ReporteClase;
import org.springframework.stereotype.Service;
import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.Element;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Servicio encargado de crear el archivo PDF del reporte de clases.
 */
@Service
public class ReportePdfService {

    /**
     * Generar un archivo PDF con los datos del reporte de clases.
     *
     * @param reportes lista con los datos de las clases.
     * @param fechaInicio fecha inicial del reporte.
     * @param fechaFin fecha final del reporte.
     * @return archivo PDF convertido en un arreglo de bytes.
     * @throws IOException si ocurre un error al generar el archivo.
     */
    public byte[] generarPDFClases(List<ReporteClase> reportes, LocalDate fechaInicio, LocalDate fechaFin) throws IOException{

        //Crear un espacio para guardar el archivo PDF
        ByteArrayOutputStream salida = new ByteArrayOutputStream();

        //Crear el documento PDF en orientacion horizontal
        Document documento = new Document(PageSize.A4.rotate(), 15, 15, 36, 36);

        try{

            //Crear el escritor del documento PDF
            PdfWriter.getInstance(documento, salida);

            //Abrir el documento para agregar contenido
            documento.open();

            //Agregar el titulo del reporte
            documento.add(new Paragraph("Reporte de Clases del gimnasio"));

            //Agregar agregar el periodo consultado
            documento.add(new Paragraph("Periodo: " + fechaInicio + " al " + fechaFin));

            //Agregar un espacio despues del titulo
            documento.add(new Paragraph(" "));

            //Crear una tabla con diez columnas
            PdfPTable tabla = new PdfPTable(10);

            //Definir el ancho de la tabla
            tabla.setWidthPercentage(100);

            //Definir el ancho de cada columna
            tabla.setWidths(new float[]{
                1.8f, 1.4f, 2.3f, 1.6f, 1.5f,
                1.3f, 1.5f, 1.8f, 1.8f, 3.5f});

            //Definir los encabezados de la tabla
            String[] titulos = {
                "Clase", "Tipo", "Entrenador", "Fecha", "Hora inicio", "Hora fin", 
                "Capacidad", "Matriculados", "Cancelaciones", "Clientes matriculados"
            };

            //Agregar los encabezados a la tabla
            for (String titulo : titulos) {
                tabla.addCell(titulo);
            }

            //Recorrer los resultados del reporte
            for (ReporteClase reporte : reportes){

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

                //Crear una celda para los clientes matriculados 
                PdfPCell celdaClientes = new PdfPCell();

                //Definir el espacio interno de la celda
                celdaClientes.setPadding(5);

                //Centrar verticalmente el contenido
                celdaClientes.setVerticalAlignment(Element.ALIGN_MIDDLE);

                //Recorrer los clientes matriculados
                for (int i = 0; i < reporte.getClientesMatriculados().size(); i++) {

                    //Agregar el nombre y la cedula del cliente
                    String cliente = reporte.getClientesMatriculados().get(i).getNombre()
                    + " - Cédula: ("
                    + reporte.getClientesMatriculados().get(i).getCedula()
                    + ")";

                    //Se agrega el cliente a la celda
                    celdaClientes.addElement(new Paragraph(cliente));

                }
                //Agregar la celda de clientes a la tabla
                tabla.addCell(celdaClientes);
            }

            //Agregar la tabla al documento
            documento.add(tabla);

        }catch (DocumentException e){

            //Convertir el error del PDF en un error de entrada y salida
            throw new IOException("Error al generar el archivo PDF", e);
        }finally{

            //Cerrar el documento
            if (documento.isOpen()){
                documento.close();
            }
        }

        //Devolver el archivo PDF generado
        return salida.toByteArray();
    }
}
