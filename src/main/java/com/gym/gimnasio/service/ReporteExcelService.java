/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: ReporteExcelService.java
 * Descripción: Se encarga de generar el archivo Excel del reporte de clases.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.service;

import com.gym.gimnasio.model.ReporteClase;
import com.gym.gimnasio.model.ReporteMoroso;
import org.springframework.stereotype.Service;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Servicio encargado de crear el archivo Excel del reporte de clases.
 */
@Service
public class ReporteExcelService {

    /**
     * Generar un archivo Excel con los datos del reporte de clases.
     *
     * @param reportes lista con los datos de las clases.
     * @return archivo Excel convertido en un arreglo de bytes.
     * @throws IOException si ocurre un error al generar el archivo.
     */
    public byte[] generarExcel(List<ReporteClase> reportes) throws IOException {

        //Crear el archivo Excel
        Workbook libro = new XSSFWorkbook();

        //Crear una hoja dentro del archivo
        Sheet hoja = libro.createSheet("Reporte de Clases");

        //Crear la primera fila para los encabezados
        Row encabezado = hoja.createRow(0);

        //Definir los titulos de los columnas
        String[] titulos = {
            "Clase", "Tipo", "Entrenador", "Fecha", "Hora inicio", 
            "Hora fin", "Capacidad", "Matriculados", "Cancelaciones", "Clientes matriculados"
        };

        //Escribir los encabezados en Excel
        for (int i = 0; i < titulos.length; i++) {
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

            //Preparar la lista de clientes matriculados
            String clientes = "";

            //Recorrer los clientes de la clase
            for (int i = 0; i < reporte.getClientesMatriculados().size(); i++) {

                //Agregar nombre y cedula de cada cliente
                clientes += reporte.getClientesMatriculados().get(i).getNombre()
                + " - Cédula: ("
                + reporte.getClientesMatriculados().get(i).getCedula()
                + ")";

                //Se separe los clientes en una linea diferente
                if (i < reporte.getClientesMatriculados().size() - 1) {
                    clientes += "\n";
                }

            }

            //Se agrega los clientes a la ultima columna
            Cell celdaClientes = fila.createCell(9);
            celdaClientes.setCellValue(clientes);

            //Hace que el texto se muestre en varias lineas
            CellStyle estilo = libro.createCellStyle();
            estilo.setWrapText(true);
            celdaClientes.setCellStyle(estilo);

            //Pasar a la siguiente fila
            numeroFila++;

        }

        //Ajustar el ancho de las columnas
        for (int i = 0; i < titulos.length; i++ ){
            hoja.autoSizeColumn(i);
        }

        //Preparar un espacio para guardar el archivo Excel
        ByteArrayOutputStream salida = new ByteArrayOutputStream();

        //Escribir el contenido del Excel en la salida
        libro.write(salida);

        //Cerrar el archivo
        libro.close();

        //Devolver el archivo generado
        return salida.toByteArray();

    }

    /**
     * Generar un archivo Excel con los datos de los clientes morosos.
     *
     * @param reportes lista con los datos de los clientes morosos.
     * @return archivo Excel convertido en un arreglo de bytes.
     * @throws IOException si ocurre un error al generar el archivo.
     */
    public byte[] generarExcelMorosos(List<ReporteMoroso> reportes) throws IOException {

        //Crear el archivo Excel
        Workbook libro = new XSSFWorkbook();

        //Crear una hoja dentro del archivo
        Sheet hoja = libro.createSheet("Reporte Morosos");

        //Crear la primera fila para los encabezados
        Row encabezado = hoja.createRow(0);

        //Definir los titulos de los columnas
        String[] titulos = {
            "Cédula", "Nombre", "Contacto", "Fecha de vencimiento", "Días de atraso", 
        };

        //Escribir los encabezados en Excel
        for (int i = 0; i < titulos.length; i++) {
            encabezado.createCell(i).setCellValue(titulos[i]);
        }

        //Comenzar en la segunda fila para agregar los datos
        int numeroFila = 1;

        //Recorrer los resultados del reporte
        for (ReporteMoroso reporte : reportes) {

            //Crear una nueva fila
            Row fila = hoja.createRow(numeroFila);

            //Agregar la cedula y el nombre del cliente
            fila.createCell(0).setCellValue(reporte.getCliente().getCedula());
            fila.createCell(1).setCellValue(reporte.getCliente().getNombre());

            //Agregar el correo y telefono del cliente 
            String contacto = reporte.getCliente().getEmail()
            + " - Teléfono: "
            + reporte.getCliente().getTelefono();

            fila.createCell(2).setCellValue(contacto);

            //Agregar la fecha de vencimiento
            if (reporte.getFechaVencimiento() !=null ){
                fila.createCell(3).setCellValue(reporte.getFechaVencimiento().toString());
            }else{
                fila.createCell(3).setCellValue("Sin pagos registrados");
            }

            //Agregar los días de atraso
            if (reporte.getFechaVencimiento() != null){
                fila.createCell(4).setCellValue(reporte.getDiasAtraso());
            }else {
                fila.createCell(4).setCellValue("No aplica");
            }

            //Pasar a la siguiente fila
            numeroFila++;
        }
        
        //Ajustar el ancho de las columnas
        for (int i = 0; i < titulos.length; i++) {
            hoja.autoSizeColumn(i);
        }
        
        //Dar más espacio a la columna de contacto
        hoja.setColumnWidth(2, 45 * 256);
        
        //Preparar un espacio para guardar el archivo Excel
        ByteArrayOutputStream salida = new ByteArrayOutputStream();

        //Escribir el contenido del Excel en la salida
        libro.write(salida);

        //Cerrar el archivo
        libro.close();

        //Devolver el archivo generado
        return salida.toByteArray();

    }


}
