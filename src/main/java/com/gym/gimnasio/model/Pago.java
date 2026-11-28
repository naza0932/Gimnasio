package com.gym.gimnasio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

//Representa una tabla en la base de datos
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

    //Constructor vacío
    public Pago() {
    }

    //Constructor para crear el pago
    public Pago(Usuario cliente, LocalDate fechaPago, BigDecimal monto, LocalDate fechaVencimiento) {
        this.cliente = cliente;
        this.fechaPago = fechaPago;
        this.monto = monto;
        this.fechaVencimiento = fechaVencimiento;
      
    }


    //Getters y Setters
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
