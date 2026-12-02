package es.unican.ps.uchoteles.web;

import es.unican.ps.uchoteles.common.businesslayer.IConsultaHoteles;
import es.unican.ps.uchoteles.common.businesslayer.IGestionReservas;
import es.unican.ps.uchoteles.common.domain.DatosCliente;
import es.unican.ps.uchoteles.common.domain.DatosPago;
import es.unican.ps.uchoteles.common.domain.Habitacion;
import es.unican.ps.uchoteles.common.domain.Hotel;
import es.unican.ps.uchoteles.common.domain.Reserva;
import es.unican.ps.uchoteles.common.domain.TipoHabitacion;
import es.unican.ps.uchoteles.common.domain.TipoTarjeta;
import es.unican.ps.uchoteles.common.exceptions.DataAccessException;
import es.unican.ps.uchoteles.common.exceptions.OperacionNoValidaException;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Backing bean de Reservar. Es de sesion para que no se pierdan los datos
 * (hotel, fechas, reserva...) al pasar de una pagina a otra.
 */
@Named
@SessionScoped
public class ReservaBean implements Serializable {

    @EJB
    private IConsultaHoteles consultaHoteles;

    @EJB
    private IGestionReservas gestionReservas;

    // Datos de Central de Reservas
    private String nombreHotel;
    private String localidad;

    // Datos de Lista de hoteles
    private List<Hotel> hoteles = new ArrayList<>();
    private LocalDate entrada;
    private LocalDate salida;

    // Datos de Disponibilidad de habitaciones
    private Hotel hotelElegido;
    private List<FilaDisponibilidad> filas = new ArrayList<>();

    // Datos de Datos Reserva
    private Reserva reserva;
    private DatosCliente cliente = new DatosCliente();
    private DatosPago pago = new DatosPago();

    // Datos de Confirmacion Reserva
    private Long numeroReserva;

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

    // Boton "ver Disponibilidad" de cada hotel de la lista
    public String verDisponibilidad(Hotel hotel) {
        hotelElegido = hotel;
        filas = new ArrayList<>();
        try {
            Map<Habitacion, Integer> libres = consultaHoteles.consultarDisponibilidad(hotel, entrada, salida);
            for (Habitacion habitacion : libres.keySet()) {
                filas.add(new FilaDisponibilidad(habitacion, libres.get(habitacion)));
            }
        } catch (OperacionNoValidaException e) {
            mostrarError(e.getMessage());
            return null;
        } catch (DataAccessException e) {
            mostrarError("Error en acceso a datos");
            return null;
        }
        return "disponibilidad.xhtml";
    }

    // Boton Reservar: bloquea las habitaciones elegidas durante 10 minutos
    public String reservar() {
        Map<TipoHabitacion, Integer> seleccion = new HashMap<>();
        for (FilaDisponibilidad fila : filas) {
            if (fila.getNumero() > 0) {
                seleccion.put(fila.getHabitacion().getTipo(), fila.getNumero());
            }
        }
        try {
            reserva = gestionReservas.reservar(hotelElegido, entrada, salida, seleccion);
        } catch (OperacionNoValidaException e) {
            mostrarError(e.getMessage());
            return null;
        } catch (DataAccessException e) {
            mostrarError("Error en acceso a datos");
            return null;
        }
        cliente = new DatosCliente();
        pago = new DatosPago();
        return "datosReserva.xhtml";
    }

    // Boton Enviar: confirma la reserva con los datos del cliente y de la tarjeta
    public String enviar() {
        try {
            numeroReserva = gestionReservas.confirmarReserva(reserva.getId(), cliente, pago);
        } catch (OperacionNoValidaException e) {
            mostrarError(e.getMessage());
            return null;
        } catch (DataAccessException e) {
            mostrarError("Error en acceso a datos");
            return null;
        }
        return "confirmacion.xhtml";
    }

    // Boton Volver: vuelve a la lista de hoteles
    public String volver() {
        return "hoteles.xhtml";
    }

    // Botones Inicio y Cerrar: vuelven a la primera pagina y borran todo
    public String inicio() {
        nombreHotel = null;
        localidad = null;
        hoteles = new ArrayList<>();
        entrada = null;
        salida = null;
        hotelElegido = null;
        filas = new ArrayList<>();
        reserva = null;
        cliente = new DatosCliente();
        pago = new DatosPago();
        numeroReserva = null;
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

    public Hotel getHotelElegido() {
        return hotelElegido;
    }

    public List<FilaDisponibilidad> getFilas() {
        return filas;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public DatosCliente getCliente() {
        return cliente;
    }

    public DatosPago getPago() {
        return pago;
    }

    public TipoTarjeta[] getTiposTarjeta() {
        return TipoTarjeta.values();
    }

    public Long getNumeroReserva() {
        return numeroReserva;
    }
}