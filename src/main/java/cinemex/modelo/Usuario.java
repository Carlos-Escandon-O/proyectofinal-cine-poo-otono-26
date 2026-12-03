package cinemex.modelo;

import cinemex.util.HashUtil;

public abstract class Usuario {
    private int id;
    private String nombre;
    private String correo;
    private String passwordHash;

    protected Usuario() {
    }

    protected Usuario(int id, String nombre, String correo, String passwordHash) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.passwordHash = passwordHash;
    }

    public boolean validarCredenciales(String contrasena) {
        return contrasena != null && HashUtil.verificar(contrasena, passwordHash);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public abstract String getRol();

    @Override
    public String toString() {
        return nombre;
    }
}
