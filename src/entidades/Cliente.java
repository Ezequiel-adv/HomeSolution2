package entidades;

public class Cliente {
    private String nombre;
    private String telefono;
    private String mail;

    public Cliente(String nombre, String telefono, String mail) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono del cliente no puede estar vacío.");
        }
        if (mail == null || mail.isBlank() || !mail.contains("@")) {
            throw new IllegalArgumentException("El mail del cliente no es válido.");
        }
        this.nombre = nombre.trim();
        this.telefono = telefono.trim();
        this.mail = mail.trim();
    }

    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public String getMail() { return mail; }
}
