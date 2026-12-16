/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: Reserva.java
 * Descripción: Representa las reservas realizadas por los clientes para las clases del gimnasio.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio.model;

import jakarta.persistence.*;

/**
 * Representa la tabla de reservas en la base de datos.
 * Guarda el cliente, la clase reservada y el estado de cada reserva.
 */
@Entity 
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Cliente realiza su reserva y se relaciona con la tabla de usuarios
    @ManyToOne 
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    //Clase en la que realiza la reserva y se relaciona con la tabla de clases
    @ManyToOne 
    @JoinColumn(name = "clase_id", nullable = false)
    private Clase clase;

    //Estado actual de la reserva
    @Enumerated(EnumType.STRING)
    private EstadoReserva estado = EstadoReserva.ACTIVA;

    /**
     * Constructor vacío que permite crear una reserva sin asignar sus datos inicialmente.
     */
    public Reserva(){

    }

    /**
     * Constructor que permite crear una reserva indicando el cliente y la clase.
     *
     * @param cliente cliente que realiza la reserva.
     * @param clase clase que desea reservar.
     */
    public Reserva(Usuario cliente, Clase clase){
        this.cliente = cliente;
        this.clase = clase;
        this.estado = EstadoReserva.ACTIVA;
    }

    //Getters y setters, permite consultar y modificar los datos de la reserva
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

    public Clase getClase() {
        return clase;
    }

    public void setClase(Clase clase) {
        this.clase =  clase;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public void setEstado(EstadoReserva estado) {
        this.estado =  estado;
    }

    
}
