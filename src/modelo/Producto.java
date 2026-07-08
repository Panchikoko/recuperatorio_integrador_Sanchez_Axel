package modelo;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Producto implements Serializable {
    private static final long serialVersionUID = 1L;
    
    protected String nombre;
    protected String dosis;
    protected LocalDate fechaVencimiento;

    public Producto(String nombre, String dosis, LocalDate fechaVencimiento) {
        this.nombre = nombre;
        this.dosis = dosis;
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDosis() { return dosis; }
    public void setDosis(String dosis) { this.dosis = dosis; }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    
    public abstract String getTipo();

    @Override
    public String toString() {
        return "[" + getTipo() + "] " + nombre + " (" + dosis + ") - Vence: " + fechaVencimiento;
    }
}
