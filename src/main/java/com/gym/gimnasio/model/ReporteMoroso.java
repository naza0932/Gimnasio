package com.gym.gimnasio.model;

import java.time.LocalDate;

//Contiene los datos necesarios para poder mostrar el reporte de los clientes morosos
public class ReporteMoroso {

    //Cliente que se encuentra moroso
    private Usuario cliente;

    //Fecha de vencimiento del ultimo pago
    private LocalDate fechaVencimiento;

    //Cantidad de días de atraso
    private Long diasAtraso;

    //Constructor para crear el reporte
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
