package cinemex.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Sala {
    private int id;
    private int cineId;
    private int numero;
    private TipoSala tipo;
    private int filas;
    private int columnas;
    private final List<Asiento> asientos = new ArrayList<>();

    public Sala() {
    }

    public Sala(int id, int cineId, int numero, TipoSala tipo, int filas, int columnas) {
        this.id = id;
        this.cineId = cineId;
        this.numero = numero;
        this.tipo = tipo;
        this.filas = filas;
        this.columnas = columnas;
    }

    public List<Asiento> getAsientos() {
        return Collections.unmodifiableList(asientos);
    }

    public void setAsientos(List<Asiento> asientos) {
        this.asientos.clear();
        if (asientos != null) {
            this.asientos.addAll(asientos);
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCineId() { return cineId; }
    public void setCineId(int cineId) { this.cineId = cineId; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public TipoSala getTipo() { return tipo; }
    public void setTipo(TipoSala tipo) { this.tipo = tipo; }
    public int getFilas() { return filas; }
    public void setFilas(int filas) { this.filas = filas; }
    public int getColumnas() { return columnas; }
    public void setColumnas(int columnas) { this.columnas = columnas; }

    @Override
    public String toString() {
        return "Sala " + numero + " (" + tipo + ")";
    }
}
