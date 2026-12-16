/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: EstadoReserva.java
 * Descripción: Define los estados que puede tener una reserva.
 * Fecha: 16/12/2026
 */
package com.gym.gimnasio.model;

/**
 * Define los posibles estados de una reserva.
 * Permite identificar si una reserva está activa o cancelada.
 */
public enum EstadoReserva {

    //La reserva se encuentra activa
    ACTIVA,

    //La reserva fue cancelada
    CANCELADA
}
