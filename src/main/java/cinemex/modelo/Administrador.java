package cinemex.modelo;

public class Administrador extends Usuario {
    public Administrador() {
    }

    public Administrador(int id, String nombre, String correo, String passwordHash) {
        super(id, nombre, correo, passwordHash);
    }

    @Override
    public String getRol() {
        return "ADMINISTRADOR";
    }
}
