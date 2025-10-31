package entidades;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

public class HomeSolution implements IHomeSolution{
	private Map<Integer, Proyecto> proyectos = new HashMap<>();
	private Map<Integer, Empleado> empleados = new HashMap<>();
	private int nextLegajo ; // para generar legajos únicos
	private int nextNumeroProyecto;
	public HomeSolution() {
        this.empleados = new HashMap<>();
        this.proyectos = new HashMap<>();
        this.nextLegajo = 1;
        this.nextNumeroProyecto = 1;
    }

	@Override
	public void registrarEmpleado(String nombre, double valor) throws IllegalArgumentException {
	    if (nombre == null || nombre.isBlank()) {
	        throw new IllegalArgumentException("El nombre del empleado no puede estar vacío.");
	    }

	    if (valor <= 0) {
	        throw new IllegalArgumentException("El valor por hora debe ser mayor que 0.");
	    }

	    int legajo = nextLegajo;
	    nextLegajo = nextLegajo + 1;

	    Empleado nuevo = new EmpleadoContratado(legajo, nombre, "", "", valor);

	    if (empleados.containsKey(legajo)) {
	        throw new IllegalArgumentException("Ya existe un empleado con el legajo " + legajo);
	    }

	    empleados.put(legajo, nuevo);
	}

	@Override
	public void registrarEmpleado(String nombre, double valor, String categoria) throws IllegalArgumentException {
	    if (nombre == null || nombre.isBlank()) {
	        throw new IllegalArgumentException("El nombre del empleado no puede estar vacío.");
	    }

	    if (valor <= 0) {
	        throw new IllegalArgumentException("El valor por día debe ser mayor que 0.");
	    }

	    if (categoria == null || categoria.isBlank()) {
	        throw new IllegalArgumentException("La categoría no puede estar vacía.");
	    }

	    String categoriaMayus = categoria.toUpperCase();
	    if (!categoriaMayus.equals("INICIAL") && !categoriaMayus.equals("TECNICO") && !categoriaMayus.equals("EXPERTO")) {
	        throw new IllegalArgumentException("Categoría inválida. Debe ser INICIAL, TECNICO o EXPERTO.");
	    }

	    int legajo = nextLegajo;
	    nextLegajo = nextLegajo + 1;

	    Empleado nuevo = new EmpleadoPermanente(legajo, nombre, "", "", valor, categoriaMayus);

	    if (empleados.containsKey(legajo)) {
	        throw new IllegalArgumentException("Ya existe un empleado con el legajo " + legajo);
	    }

	    empleados.put(legajo, nuevo);
	}


	@Override
	public void registrarProyecto(String[] titulos, String[] descripciones, double[] dias,
	                              String domicilio, String[] cliente, String inicio, String fin) {
	    // Validaciones mínimas propias del “cascarón”:
	    if (domicilio == null || domicilio.isBlank())
	        throw new IllegalArgumentException("El domicilio no puede estar vacío");
	    if (cliente == null || cliente.length < 3)
	        throw new IllegalArgumentException("Cliente debe ser {nombre, mail, telefono}");
	    if (inicio == null || inicio.isBlank() || fin == null || fin.isBlank())
	        throw new IllegalArgumentException("Fechas inválidas");

	    final LocalDate fInicio = LocalDate.parse(inicio); // YYYY-MM-DD
	    final LocalDate fFinEstimada = LocalDate.parse(fin);
	    if (fFinEstimada.isBefore(fInicio))
	        throw new IllegalArgumentException("La fecha estimada no puede ser anterior al inicio");

	    final String nombre = cliente[0];
	    final String mail   = cliente[1];
	    final String tel    = cliente[2];
	    Cliente cli = new Cliente(nombre, tel, mail); // tu ctor (nombre, telefono, mail)

	    int numero = nextNumeroProyecto++;
	    if (proyectos.containsKey(numero))
	        throw new IllegalArgumentException("Número de proyecto ya existente: " + numero);

	    Proyecto p = new Proyecto(numero, cli, domicilio.trim(), fInicio, fFinEstimada);

	    // 👉 Delegación correcta: Proyecto gestiona sus propias tareas
	    p.agregarTareas(titulos, descripciones, dias);

	    proyectos.put(numero, p);
	}

	@Override
	public void asignarResponsableEnTarea(Integer numero, String titulo) throws Exception {
	    if (numero == null || numero <= 0)
	        throw new IllegalArgumentException("Número de proyecto inválido.");
	    if (titulo == null || titulo.isBlank())
	        throw new IllegalArgumentException("El título no puede estar vacío.");

	    Proyecto p = proyectos.get(numero);
	    if (p == null)
	        throw new IllegalStateException("Proyecto inexistente: " + numero);
	    if (p.getEstado() == EstadoProyecto.FINALIZADO)
	        throw new IllegalStateException("El proyecto ya está finalizado.");

	    Tarea t = p.getTareas().get(titulo);
	    if (t == null)
	        throw new IllegalArgumentException("Tarea inexistente: " + titulo);
	    if (t.tieneEmpleadoAsignado())
	        throw new IllegalStateException("La tarea ya tiene responsable.");

	    // Delegamos: “primer libre” = el primero que encuentre en la iteración
	    Empleado elegido = Empleado.seleccionarPrimerLibre(empleados.values());

	    if (elegido == null) {
	        p.setEstadoPendiente();  // o p.setEstado(EstadoProyecto.PENDIENTE)
	        throw new IllegalStateException("No hay empleados disponibles.");
	    }

	    t.asignarEmpleado(elegido);
	    p.getHistorialEmpleados().add(elegido);
	    // opcional: p.setEstadoActivoSiCorresponde();
	}



	@Override
	public void asignarResponsableMenosRetraso(Integer numero, String titulo) throws Exception {
	    if (numero == null || numero <= 0)
	        throw new IllegalArgumentException("Número de proyecto inválido.");
	    if (titulo == null || titulo.isBlank())
	        throw new IllegalArgumentException("El título no puede estar vacío.");

	    Proyecto p = proyectos.get(numero);
	    if (p == null)
	        throw new IllegalStateException("Proyecto inexistente: " + numero);
	    if (p.getEstado() == EstadoProyecto.FINALIZADO)
	        throw new IllegalStateException("El proyecto ya está finalizado.");

	    Tarea t = p.getTareas().get(titulo);
	    if (t == null)
	        throw new IllegalArgumentException("Tarea inexistente: " + titulo);
	    if (t.tieneEmpleadoAsignado())
	        throw new IllegalStateException("La tarea ya tiene responsable.");

	    // Delegamos la elección del empleado a la propia clase Empleado
	    Empleado elegido = Empleado.seleccionarLibreMenosRetraso(empleados.values());

	    if (elegido == null) {
	        p.setEstadoPendiente();  // o p.setEstado(EstadoProyecto.PENDIENTE)
	        throw new IllegalStateException("No hay empleados disponibles.");
	    }

	    // Asignar y actualizar
	    t.asignarEmpleado(elegido);
	    p.getHistorialEmpleados().add(elegido);
	    // opcional: p.setEstadoActivoSiCorresponde();
	}



	@Override
	public void registrarRetrasoEnTarea(Integer numero, String titulo, double cantidadDias)
			throws IllegalArgumentException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void agregarTareaEnProyecto(Integer numero, String titulo, String descripcion, double dias)
			throws IllegalArgumentException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void finalizarTarea(Integer numero, String titulo) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void finalizarProyecto(Integer numero, String fin) throws IllegalArgumentException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void reasignarEmpleadoEnProyecto(Integer numero, Integer legajo, String titulo) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void reasignarEmpleadoConMenosRetraso(Integer numero, String titulo) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public double costoProyecto(Integer numero) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public List<Tupla<Integer, String>> proyectosFinalizados() {
	    List<Tupla<Integer, String>> finalizados = new ArrayList<>();

	    for (Proyecto p : proyectos.values()) {
	        Tupla<Integer, String> resumen = p.resumenFinalizado();
	        if (resumen != null) {
	            finalizados.add(resumen);
	        }
	    }

	    return finalizados;
	}

	@Override
	public List<Tupla<Integer, String>> proyectosPendientes() {
	    List<Tupla<Integer, String>> pendientes = new ArrayList<>();

	    for (Proyecto p : proyectos.values()) {
	        Tupla<Integer, String> resumen = p.resumenPendiente();
	        if (resumen != null) {
	            pendientes.add(resumen);
	        }
	    }

	    return pendientes;
	}

	@Override
	public List<Tupla<Integer, String>> proyectosActivos() {
	    List<Tupla<Integer, String>> activos = new ArrayList<>();

	    for (Proyecto p : proyectos.values()) {
	        Tupla<Integer, String> resumen = p.resumenActivo();
	        if (resumen != null) {
	            activos.add(resumen);
	        }
	    }

	    return activos;
	}

	@Override
	public Object[] empleadosNoAsignados() {
	    List<Integer> libres = new ArrayList<>();

	    for (Empleado e : empleados.values()) {
	        if (e.estaLiberado()) {
	            libres.add(e.getLegajo()); 
	        }
	    }

	    return libres.toArray();
	}

	@Override
	public boolean estaFinalizado(Integer numero) {
	    Proyecto p = proyectos.get(numero);  // buscamos el proyecto por su número
	    if (p == null) {
	        return false;  // si no existe el proyecto, consideramos que no está finalizado
	    }
	    return p.estaFinalizado();  
	}

	@Override
	public int consultarCantidadRetrasosEmpleado(Integer legajo) {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public List<Tupla<Integer, String>> empleadosAsignadosAProyecto(Integer numero) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Object[] tareasProyectoNoAsignadas(Integer numero) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Object[] tareasDeUnProyecto(Integer numero) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String consultarDomicilioProyecto(Integer numero) {
		// TODO Auto-generated method stub
		return null;
	}


	@Override
	public List<Tupla<Integer, String>> empleados() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String consultarProyecto(Integer numero) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean tieneRestrasos(Integer legajo) {
		// TODO Auto-generated method stub
		return false;
	}

}
