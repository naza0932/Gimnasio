/*
 * Universidad Central
 * Curso: Programación de Lenguajes de Cuarta Generación
 * Proyecto: Sistema de Reserva de Clases de Gimnasio
 * Integrantes: Nazareth Alvarado Huete (Cédula: 208540771)
 * Archivo: GimnasioApplication.java
 * Descripción: Clase principal que inicia la aplicación Spring Boot.
 * Fecha: 16/12/2026
 */

package com.gym.gimnasio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal del sistema de reserva de clases gimnasio
 * La clase permite iniciar la aplicación y activar la configuración automática de Spring Boot.
 */
@SpringBootApplication
public class GimnasioApplication {

	/**
	 * Metodo principal que inicia la aplicación
	 * @param args argumentos recibidos al ejecutar el programa.
	 */

	public static void main(String[] args) {
		SpringApplication.run(GimnasioApplication.class, args);
	}

}
