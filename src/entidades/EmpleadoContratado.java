package entidades;

public class EmpleadoContratado extends Empleado {

    private double valorHora;

    public EmpleadoContratado(int legajo, String nombre, String telefono, String mail, double valorHora) {
        super(legajo, nombre, telefono, mail);
        if (valorHora <= 0) {
            throw new IllegalArgumentException("El valor por hora debe ser mayor que 0.");
        }
        this.valorHora = valorHora;
    }

    public double getValorHora() {
        return valorHora;
    }

    @Override
    public double costoPorDuracion(double dias, boolean esMedioDia) {
        double horas;
        if (esMedioDia) {
            horas = 4.0;
        } else {
            horas = dias * 8.0;
        }
        double costoTotal = valorHora * horas;
        return costoTotal;
    }
}
