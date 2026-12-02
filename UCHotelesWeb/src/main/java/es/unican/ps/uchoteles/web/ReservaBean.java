package es.unican.ps.uchoteles.web;

import es.unican.ps.uchoteles.common.businesslayer.IConsultaHoteles;
import es.unican.ps.uchoteles.common.domain.Hotel;
import es.unican.ps.uchoteles.common.exceptions.DataAccessException;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Backing bean de Reservar. Es de sesion para que no se pierdan los datos
 * (hotel, fechas...) al pasar de una pagina a otra.
 */
@Named
@SessionScoped
public class ReservaBean implements Serializable {

    @EJB
    private IConsultaHoteles consultaHoteles;

    // Datos de Central de Reservas
    private String nombreHotel;
    private String localidad;

    // Datos de Lista de hoteles
    private List<Hotel> hoteles = new ArrayList<>();
    private LocalDate entrada;
    private LocalDate salida;

    // Boton Buscar: busca por nombre y, si no hay nombre, por localidad
    public String buscar() {
        hoteles = new ArrayList<>();
        try {
            if (nombreHotel != null && !nombreHotel.isEmpty()) {
                Hotel hotel = consultaHoteles.buscarHotelPorNombre(nombreHotel);
                if (hotel == null) {
                    mostrarError("Hotel no encontrado");
                    return null;
                }
                hoteles.add(hotel);
            } else if (localidad != null && !localidad.isEmpty()) {
                hoteles = consultaHoteles.buscarHotelesPorLocalidad(localidad);
                if (hoteles.isEmpty()) {
                    mostrarError("No existen hoteles para esa localidad");
                    return null;
                }
            } else {
                mostrarError("Introduzca el nombre del hotel o la localidad");
                return null;
            }
        } catch (DataAccessException e) {
            mostrarError("Error en acceso a datos");
            return null;
        }
        return "hoteles.xhtml";
    }

    // Boton Inicio: vuelve a la primera pagina y borra todo
    public String inicio() {
        nombreHotel = null;
        localidad = null;
        hoteles = new ArrayList<>();
        entrada = null;
        salida = null;
        return "index.xhtml";
    }

    // Saca un mensaje de error en rojo en la pagina (el h:messages de la plantilla)
    private void mostrarError(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(mensaje));
    }

    public String getNombreHotel() {
        return nombreHotel;
    }

    public void setNombreHotel(String nombreHotel) {
        this.nombreHotel = nombreHotel;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public List<Hotel> getHoteles() {
        return hoteles;
    }

    public LocalDate getEntrada() {
        return entrada;
    }

    public void setEntrada(LocalDate entrada) {
        this.entrada = entrada;
    }

    public LocalDate getSalida() {
        return salida;
    }

    public void setSalida(LocalDate salida) {
        this.salida = salida;
    }
}
