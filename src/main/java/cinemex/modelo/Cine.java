package cinemex.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cine {
    private int id;
    private String nombre;
    private String direccion;
    private String ciudad;
    private final List<Sala> salas = new ArrayList<>();

    public Cine() {
    }

    public Cine(int id, String nombre, String direccion, String ciudad) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.ciudad = ciudad;
    }

    public List<Sala> getSalas() {
        return Collections.unmodifiableList(salas);
    }

    public void setSalas(List<Sala> salas) {
        this.salas.clear();
        if (salas != null) {
            this.salas.addAll(salas);
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    @Override
    public String toString() {
        return nombre;
    }
}
