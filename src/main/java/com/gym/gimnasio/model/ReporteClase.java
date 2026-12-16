/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: ReporteClase.java
 * Descripción: Guarda los datos necesarios para generar el reporte de clases.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.model;

import java.util.List;

/**
 * Guarda la información que se utiliza para mostrar el reporte de clases.
 * Incluye los datos de la clase, los matriculados, las cancelaciones y sus clientes.
 */
public class ReporteClase {

    //Datos de la clase
    private Clase clase;

    //Cantidad de reservas activas
    private int matriculados;

    //Cantidad de reservas canceladas
    private int cancelaciones;

    //Lista de clientes que tienen reservas activas
    private List<Usuario> clientesMatriculados;

    /**
     * Constructor que permite guardar todos los datos del reporte.
     *
     * @param clase clase que aparece en el reporte.
     * @param matriculados cantidad de clientes matriculados.
     * @param cancelaciones cantidad de reservas canceladas.
     * @param clientesMatriculados lista de clientes matriculados.
     */
    public ReporteClase(Clase clase, int matriculados, int cancelaciones, List<Usuario> clientesMatriculados) {
        this.clase = clase;
        this.matriculados = matriculados;
        this.cancelaciones = cancelaciones;
        this.clientesMatriculados = clientesMatriculados;
    }

    //Obtener datos de la clase
    public Clase getClase() {
        return clase;
    }

    //Obtener cantidad de matriculados
    public int getMatriculados() {
        return matriculados;
    }

    //Obtener cantidad de cancelaciones
    public int getCancelaciones() {
        return cancelaciones;
    }

    //Obtener lista de clientes matriculados
    public List<Usuario> getClientesMatriculados() {
        return clientesMatriculados;
    }

}
