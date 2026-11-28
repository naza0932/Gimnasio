package com.gym.gimnasio.model;

import jakarta.persistence.*;

@Entity 
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Cliente realiza su reserva
    @ManyToOne 
    @JoinColumn(name = "cliente_id", nullable = false)
    private Usuario cliente;

    //Clase en la que realiza la reserva
    @ManyToOne 
    @JoinColumn(name = "clase_id", nullable = false)
    private Clase clase;

    //Estado actual de la reserva
    @Enumerated(EnumType.STRING)
    private EstadoReserva estado = EstadoReserva.ACTIVA;

    //Constructor vacio
    public Reserva(){

    }

    //Constructor para crear una reserva
    public Reserva(Usuario cliente, Clase clase){
        this.cliente = cliente;
        this.clase = clase;
        this.estado = EstadoReserva.ACTIVA;
    }

    //Getters y setters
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
