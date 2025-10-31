package entidades;

public class EmpleadoPermanente extends Empleado {

    private double valorDia;
    private String categoria;

    public EmpleadoPermanente(int legajo, String nombre, String telefono, String mail, double valorDia, String categoria) {
        super(legajo, nombre, telefono, mail);

        if (valorDia <= 0) {
            throw new IllegalArgumentException("El valor por día debe ser mayor que 0.");
        }

        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("La categoría no puede ser nula ni vacía.");
        }

        String categoriaMayus = categoria.toUpperCase();
        if (!categoriaMayus.equals("INICIAL") && !categoriaMayus.equals("TECNICO") && !categoriaMayus.equals("EXPERTO")) {
            throw new IllegalArgumentException("Categoría inválida: " + categoria);
        }

        this.valorDia = valorDia;
        this.categoria = categoriaMayus;
    }

    public double getValorDia() {
        return valorDia;
    }

    public String getCategoria() {
        return categoria;
    }

    @Override
    public double costoPorDuracion(double dias, boolean esMedioDia) {
        double costoTotal;
        if (esMedioDia) {
            // Si la tarea dura medio día, se cobra el día completo
            costoTotal = valorDia;
        } else {
            costoTotal = valorDia * dias;
        }

        // Agrega el 2% si el empleado no tuvo retrasos
        if (this.tuvoRetrasos() == false) {
            double adicional = costoTotal * 0.02;
            costoTotal = costoTotal + adicional;
        }

        return costoTotal;
    }
}
