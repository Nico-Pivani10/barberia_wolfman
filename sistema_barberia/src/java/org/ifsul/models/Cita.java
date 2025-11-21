package models;

import java.sql.Date;
import java.sql.Time;

public class Cita {
    private int id;
    private Date fecha;
    private Time hora;
    private int clienteId;
    private int barberoId;
    private String estado;
    private String observaciones;
    private String nombreCliente;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public Time getHora() { return hora; }
    public void setHora(Time hora) { this.hora = hora; }

    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }

    public int getBarberoId() { return barberoId; }
    public void setBarberoId(int barberoId) { this.barberoId = barberoId; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
}
