package entidades;

import java.util.Collection;

public abstract class Empleado {
	// == Atributos comunes ==
    protected int legajo;
    protected String nombre;
    protected String telefono;
    protected String mail;
    protected boolean libre;          // true = disponible, false = asignado
    protected int cantidadRetrasos;   // cantidad de tareas con retraso acumuladas

    // == Constructor ==
    public Empleado(int legajo, String nombre, String telefono, String mail) {
        if (legajo <= 0) throw new IllegalArgumentException("El legajo debe ser mayor a 0.");
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre no puede ser vacío.");
        if (telefono == null || telefono.isBlank()) throw new IllegalArgumentException("El teléfono no puede ser vacío.");
        if (mail == null || mail.isBlank() || !mail.contains("@")) throw new IllegalArgumentException("El mail no es válido.");

        this.legajo = legajo;
        this.nombre = nombre.trim();
        this.telefono = telefono.trim();
        this.mail = mail.trim();
        this.libre = true;           // todo empleado inicia libre
        this.cantidadRetrasos = 0;   // sin retrasos al crearse
    }

    // == Getters ==
    public int getLegajo() { return legajo; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getMail() { return mail; }
    public boolean estaLibre() { return libre; }
    public int getCantidadRetrasos() { return cantidadRetrasos; }
    // == Métodos comunes ==
    
    public void asignar() { this.libre = false; }

    public void liberar() { this.libre = true; }
    
    public boolean estaLiberado() { return libre; }

    public void registrarRetraso() { this.cantidadRetrasos++; }

    public boolean tuvoRetrasos() { return cantidadRetrasos > 0; }
    
    // Metodo abstrac 
    // Cada clase debe implementar el suyo
    public abstract double costoPorDuracion(double dias, boolean esMedioDia);
 // Menos retrasos; si empata, menor legajo
    public static Empleado seleccionarLibreMenosRetraso(java.util.Collection<Empleado> pool) {
        Empleado mejor = null;
        for (Empleado e : pool) {
            if (e != null && e.estaLiberado()) {
                if (mejor == null
                    || e.getCantidadRetrasos() < mejor.getCantidadRetrasos()
                    || (e.getCantidadRetrasos() == mejor.getCantidadRetrasos()
                        && e.getLegajo() < mejor.getLegajo())) {
                    mejor = e;
                }
            }
        }
        return mejor;
    }
    @Override
    public String toString() {
        String estado;
        if (libre) {
            estado = " (libre)";
        } else {
            estado = " (asignado)";
        }
        return "Legajo: " + legajo + " - " + nombre + estado + " | Retrasos: " + cantidadRetrasos;
    }
    public static Empleado seleccionarPrimerLibre(Collection<Empleado> pool) {
        if (pool == null) return null;
        for (Empleado e : pool) {
            if (e != null && e.estaLiberado()) {
                return e;  // “primero que encuentre”
            }
        }
        return null; // ninguno libre
    }

    
}
