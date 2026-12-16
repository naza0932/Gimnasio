/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: Pago.java
 * Descripción: Representa los pagos realizados por los clientes y el vencimiento de sus membresías.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa la tabla de pagos en la base de datos.
 * Guarda el cliente, la fecha, el monto y el vencimiento de cada pago.
 */
@Entity
@Table(name = "pagos")
public class Pago {

    //Identificador único
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    //Cliente al que pertenece el pago
    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    //Fecha en que se realizo el pago
    @NotNull (message = "La fecha de pago es obligatoria!")
    private LocalDate fechaPago;

    //Monto del pago
    @NotNull(message = "El monto es obligatorio!")
    @Positive(message = "El monto debe ser mayor que cero")
    private BigDecimal monto;

    //Fecha maxima en la que la membresia queda cubierta
    @NotNull(message = "La fecha de vencimiento es obligatoria!")
    private LocalDate fechaVencimiento;

    /**
     * Constructor vacío que permite crear un pago sin asignar sus datos inicialmente.
     */
    public Pago() {
    }

    /**
     * Constructor que permite crear un pago con los datos del cliente y del pago.
     *
     * @param cliente cliente al que pertenece el pago.
     * @param fechaPago fecha en que se realizó el pago.
     * @param monto cantidad de dinero pagada.
     * @param fechaVencimiento fecha hasta la cual queda cubierta la membresía.
     */
    public Pago(Usuario cliente, LocalDate fechaPago, BigDecimal monto, LocalDate fechaVencimiento) {
        this.cliente = cliente;
        this.fechaPago = fechaPago;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
      
    }


    //Getters y Setters, permiten consultar y modificar los datos del pago
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getCliente() {
        return cliente;
    }

    public void setCliente(Usuario cliente) {
        this.cliente = cliente;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

   
    
}
