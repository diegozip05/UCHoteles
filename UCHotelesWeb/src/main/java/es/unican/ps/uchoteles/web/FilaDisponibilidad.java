package es.unican.ps.uchoteles.web;

import es.unican.ps.uchoteles.common.domain.Habitacion;

import java.io.Serializable;

/** Una fila de la tabla de disponibilidad: el tipo de habitacion, cuantas quedan y cuantas quiere el usuario. */
public class FilaDisponibilidad implements Serializable {

    private Habitacion habitacion;
    private int libres;
    private int numero;

    public FilaDisponibilidad(Habitacion habitacion, int libres) {
        this.habitacion = habitacion;
        this.libres = libres;
        this.numero = 0;
    }

    public Habitacion getHabitacion() {
        return habitacion;
    }

    public int getLibres() {
        return libres;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }
}