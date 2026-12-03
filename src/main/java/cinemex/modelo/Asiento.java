package cinemex.modelo;

import java.util.Objects;

public class Asiento {
    private int id;
    private int salaId;
    private char fila;
    private int numero;

    public Asiento() {
    }

    public Asiento(int id, int salaId, char fila, int numero) {
        this.id = id;
        this.salaId = salaId;
        this.fila = fila;
        this.numero = numero;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getSalaId() { return salaId; }
    public void setSalaId(int salaId) { this.salaId = salaId; }
    public char getFila() { return fila; }
    public void setFila(char fila) { this.fila = fila; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    @Override
    public String toString() {
        return fila + "-" + numero;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Asiento other)) return false;
        return salaId == other.salaId && fila == other.fila && numero == other.numero;
    }

    @Override
    public int hashCode() {
        return Objects.hash(salaId, fila, numero);
    }
}
