package entidades;

import java.util.ArrayList;
import java.util.List;

public class Tarea {

    // ===== Atributos =====
    private String titulo;
    private String descripcion;
    private double diasEstimados;
    private double diasRetraso;
    private EstadoTarea estado;          // Enum: PENDIENTE, EN_CURSO, FINALIZADA
    private Empleado empleadoActual;     // Puede ser null
    private List<Empleado> historialEmpleados;

    // ===== Constructor =====
    public Tarea(String titulo, String descripcion, double diasEstimados) {
        if (titulo == null || titulo.isBlank())
            throw new IllegalArgumentException("El título de la tarea no puede ser vacío.");
        if (descripcion == null || descripcion.isBlank())
            throw new IllegalArgumentException("La descripción no puede ser vacía.");
        if (diasEstimados <= 0)
            throw new IllegalArgumentException("Los días estimados deben ser mayores que 0.");

        this.titulo = titulo;
        this.descripcion = descripcion;
        this.diasEstimados = diasEstimados;
        this.diasRetraso = 0;
        this.estado = EstadoTarea.PENDIENTE;
        this.empleadoActual = null;
        this.historialEmpleados = new ArrayList<>();
    }

    // ===== Métodos principales =====

    /** Asigna un empleado y marca la tarea como EN_CURSO */
    public void asignarEmpleado(Empleado e) {
        if (e == null) throw new IllegalArgumentException("Empleado nulo");
        if (empleadoActual != null)
            throw new IllegalStateException("La tarea ya tiene un empleado asignado.");

        this.empleadoActual = e;
        this.estado = EstadoTarea.EN_CURSO;
        this.historialEmpleados.add(e);
        e.asignar();  // marca al empleado como ocupado
    }

    /** Registra un retraso (afecta la duración real y el proyecto) */
    public void registrarRetraso(double dias) {
        if (dias < 0) throw new IllegalArgumentException("El retraso no puede ser negativo.");
        this.diasRetraso += dias;
        if (empleadoActual != null)
            empleadoActual.registrarRetraso();
    }

    /** Marca la tarea como finalizada y libera al empleado */
    public void finalizar() {
        if (estado == EstadoTarea.FINALIZADA)
            throw new IllegalStateException("La tarea ya está finalizada.");

        this.estado = EstadoTarea.FINALIZADA;
        if (empleadoActual != null) {
            empleadoActual.liberar();
            empleadoActual = null;
        }
    }

    /** Duración total de la tarea (estimada + retraso) */
    public double duracionReal() {
        return diasEstimados + diasRetraso;
    }

    /** Indica si es de medio día */
    public boolean esMedioDia() {
        return diasEstimados == 0.5;
    }

    /** Costo calculado según tipo de empleado */
    public double costoParaProyecto() {
        if (historialEmpleados.isEmpty())
            return 0;

        Empleado responsable = historialEmpleados.get(historialEmpleados.size() - 1);
        return responsable.costoPorDuracion(duracionReal(), esMedioDia());
    }

    // ===== Getters y Setters =====

    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public double getDiasEstimados() { return diasEstimados; }
    public double getDiasRetraso() { return diasRetraso; }
    public EstadoTarea getEstado() { return estado; }
    public Empleado getEmpleadoActual() { return empleadoActual; }
    public List<Empleado> getHistorialEmpleados() { return historialEmpleados; }

    public boolean tieneEmpleadoAsignado() {
        return empleadoActual != null;
    }

    @Override
    public String toString() {
        return titulo; // según lo que pide la Tercera Parte
    }
}
