/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: ReporteMoroso.java
 * Descripción: Guarda los datos necesarios para mostrar el reporte de clientes morosos.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.model;

import java.time.LocalDate;

/**
 * Guarda la información de los clientes que tienen pagos vencidos.
 * Incluye el cliente, la fecha de vencimiento y los días de atraso.
 */
public class ReporteMoroso {

    //Cliente que se encuentra moroso
    private Usuario cliente;

    //Fecha de vencimiento del ultimo pago
    private LocalDate fechaVencimiento;

    //Cantidad de días de atraso
    private Long diasAtraso;

    /**
     * Constructor que permite guardar todos los datos del reporte.
     *
     * @param cliente cliente que tiene el pago vencido.
     * @param fechaVencimiento fecha en que venció el último pago.
     * @param diasAtraso cantidad de días que lleva de atraso.
     */
    public ReporteMoroso(Usuario cliente, LocalDate fechaVencimiento, Long diasAtraso) {
        this.cliente = cliente;
        this.fechaVencimiento = fechaVencimiento;
        this.diasAtraso = diasAtraso;
    }

    //Obtener el cliente
    public Usuario getCliente() {
        return cliente;
    }

    //Obtener la fecha de vencimiento
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    //Obtener dias de atraso
    public Long getDiasAtraso() {
        return diasAtraso;
    }
    
}
