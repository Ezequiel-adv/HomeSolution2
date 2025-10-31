package entidades;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Proyecto {

    // ====== Atributos ======
    private Map<String, Tarea> tareas;
    private Cliente cliente;
    private String direccion;
    private int numero;
    private LocalDate fechaInicio;
    private LocalDate fechaEstimadaFin;
    private LocalDate fechaRealFin;
    private EstadoProyecto estado;
    private boolean huboRetrasos;
    private double costoBase;
    private double costoCached;
    private List<Empleado> historialEmpleados;
    private String estadoProyecto; // si querés mantenerlo como texto también

    // ====== Constructor ======
    public Proyecto(int numero, Cliente cliente, String direccion,
                    LocalDate fechaInicio, LocalDate fechaEstimadaFin) {

        if (numero <= 0) {
            throw new IllegalArgumentException("El número de proyecto debe ser mayor que 0.");
        }

        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }

        if (direccion == null || direccion.isBlank()) {
            throw new IllegalArgumentException("La dirección no puede estar vacía.");
        }

        if (fechaInicio == null || fechaEstimadaFin == null) {
            throw new IllegalArgumentException("Las fechas no pueden ser nulas.");
        }

        if (fechaEstimadaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha estimada de fin no puede ser anterior a la de inicio.");
        }

        this.numero = numero;
        this.cliente = cliente;
        this.direccion = direccion.trim();
        this.fechaInicio = fechaInicio;
        this.fechaEstimadaFin = fechaEstimadaFin;
        this.fechaRealFin = fechaEstimadaFin;   // al crear el proyecto son iguales
        this.estado = EstadoProyecto.ACTIVO;    // o el valor inicial que use tu enum
        this.huboRetrasos = false;
        this.costoBase = 0.0;
        this.costoCached = 0.0;
        this.tareas = new HashMap<>();
        this.historialEmpleados = new ArrayList<>();
        this.estadoProyecto = "ACTIVO";
    }
    public void agregarTarea(String titulo, String descripcion, double dias) {
        if (titulo == null || titulo.isBlank()) throw new IllegalArgumentException("Título inválido");
        if (descripcion == null || descripcion.isBlank()) throw new IllegalArgumentException("Descripción inválida");
        if (dias <= 0) throw new IllegalArgumentException("Los días deben ser > 0");
        if (tareas.containsKey(titulo)) throw new IllegalArgumentException("Tarea duplicada: " + titulo);

        Tarea t = new Tarea(titulo, descripcion, dias); // usa tu ctor real
        tareas.put(titulo, t);
        recalcularFechas(); // tu método ya previsto
    }

    public void agregarTareas(String[] titulos, String[] descripciones, double[] dias) {
        if (titulos == null || descripciones == null || dias == null) {
            throw new IllegalArgumentException("Listas de tareas nulas");
        }
        if (titulos.length != descripciones.length || titulos.length != dias.length) {
            throw new IllegalArgumentException("Las listas de tareas deben tener igual tamaño");
        }
        // Validación previa (fail-fast) para no dejar el proyecto en estado intermedio:
        for (int i = 0; i < titulos.length; i++) {
            if (titulos[i] == null || titulos[i].isBlank())
                throw new IllegalArgumentException("Título inválido en pos " + i);
            if (descripciones[i] == null || descripciones[i].isBlank())
                throw new IllegalArgumentException("Descripción inválida en pos " + i);
            if (dias[i] <= 0)
                throw new IllegalArgumentException("Días inválidos (>0) en pos " + i);
            if (tareas.containsKey(titulos[i]))
                throw new IllegalArgumentException("Tarea duplicada: " + titulos[i]);
        }
        // Alta efectiva:
        for (int i = 0; i < titulos.length; i++) {
            Tarea t = new Tarea(titulos[i], descripciones[i], dias[i]);
            tareas.put(titulos[i], t);
        }
        recalcularFechas();
    }
    private void recalcularFechas() {
        // 1) Sumar días estimados con regla: cada tarea cuenta al menos 1 día para ESTIMAR
        int diasEstimadosTotales = 0;
        double retrasosTotales = 0.0;

        for (Tarea t : tareas.values()) {
            // estimación: cada tarea aporta ceil(diasEstimados), con mínimo 1
            int aporteEstimado = (int) Math.ceil(t.getDiasEstimados());
            if (aporteEstimado < 1) aporteEstimado = 1; // convierte 0.5 en 1 para estimar
            diasEstimadosTotales += aporteEstimado;

            // real: acumula retrasos en días (puede ser fracción)
            retrasosTotales += t.getDiasRetraso();
        }

        // 2) Recalcular estimada desde fechaInicio
        //    Si no hay tareas, dejá la estimada como estaba o igual a inicio (a gusto de cátedra)
        if (diasEstimadosTotales <= 0) {
            this.fechaEstimadaFin = this.fechaInicio; // o conservar la que ya tenías
        } else {
            this.fechaEstimadaFin = this.fechaInicio.plusDays(diasEstimadosTotales);
        }

        // 3) Recalcular REAL: es estimada + ceil(retrasosTotales)
        int diasRetrasoRedondeados = (int) Math.ceil(retrasosTotales);
        this.fechaRealFin = this.fechaEstimadaFin.plusDays(diasRetrasoRedondeados);

        // 4) Bandera de huboRetrasos (opcional si la usás para costos)
        this.huboRetrasos = (diasRetrasoRedondeados > 0);
    }
    public void setEstadoActivoSiCorresponde() {
        if (this.estado == EstadoProyecto.PENDIENTE) {
            this.estado = EstadoProyecto.ACTIVO;
        }
    }
    
    public void setEstadoPendiente() {
        this.estado = EstadoProyecto.PENDIENTE;
    }




    // ====== Getters ======
    public int getNumero() {
        return numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getDireccion() {
        return direccion;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaEstimadaFin() {
        return fechaEstimadaFin;
    }

    public LocalDate getFechaRealFin() {
        return fechaRealFin;
    }

    public EstadoProyecto getEstado() {
        return estado;
    }

    public boolean isHuboRetrasos() {
        return huboRetrasos;
    }

    public double getCostoBase() {
        return costoBase;
    }

    public double getCostoCached() {
        return costoCached;
    }

    public Map<String, Tarea> getTareas() {
        return tareas;
    }

    public List<Empleado> getHistorialEmpleados() {
        return historialEmpleados;
    }

    public String getEstadoProyecto() {
        return estadoProyecto;
    }

    // ====== IREP (comentario) ======
    /*
     * IREP Proyecto:
     * - numero > 0
     * - cliente != null
     * - direccion no vacía
     * - fechaEstimadaFin >= fechaInicio
     * - fechaRealFin >= fechaInicio
     * - estado ∈ {PENDIENTE, ACTIVO, FINALIZADO}
     * - títulos de tareas únicos en el mapa
     */
    
    public boolean estaFinalizado() {
        return this.estado == EstadoProyecto.FINALIZADO;
    }

    public Tupla<Integer, String> resumenFinalizado() {
        if (estaFinalizado()) {
            return new Tupla<>(this.numero, this.direccion);
        }
        return null;
    }
    public boolean estaActivo() {
        return this.estado == EstadoProyecto.ACTIVO;
    }

    public Tupla<Integer, String> resumenActivo() {
        if (estaActivo()) {
            return new Tupla<>(this.numero, this.direccion);
        }
        return null;
    }
    public boolean estaPendiente() {
        return this.estado == EstadoProyecto.PENDIENTE;
    }

    public Tupla<Integer, String> resumenPendiente() {
        if (estaPendiente()) {
            return new Tupla<>(this.numero, this.direccion);
        }
        return null;
    }
    
    // ====== toString ======
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Proyecto Nº ").append(numero);
        sb.append(" | Cliente: ").append(cliente.getNombre());
        sb.append(" | Dirección: ").append(direccion);
        sb.append(" | Estado: ").append(estadoProyecto);
        sb.append(" | Fecha inicio: ").append(fechaInicio);
        sb.append(" | Fin estimado: ").append(fechaEstimadaFin);
        sb.append(" | Fin real: ").append(fechaRealFin);
        return sb.toString();
    }
	
}

