package cinemex.modelo;

public class Cliente extends Usuario {
    public Cliente() {
    }

    public Cliente(int id, String nombre, String correo, String passwordHash) {
        super(id, nombre, correo, passwordHash);
    }

    @Override
    public String getRol() {
        return "CLIENTE";
    }
}
