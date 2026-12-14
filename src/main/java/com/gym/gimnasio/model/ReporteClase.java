package com.gym.gimnasio.model;

import java.util.List;

public class ReporteClase {

    //Datos de la clase
    private Clase clase;

    //Cantidad de reservas activas
    private int matriculados;

    //Cantidad de reservas canceladas
    private int cancelaciones;

    //Lista de clientes que tienen reservas activas
    private List<Usuario> clientesMatriculados;

    //Constructor de los datos del reporte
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
