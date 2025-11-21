package models;

public class Servicio {
    private int id;
    private String nombre;
    private double precioBase;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }

    @Override
    public String toString() {
        return nombre + " (" + precioBase + ")";
    }
}
