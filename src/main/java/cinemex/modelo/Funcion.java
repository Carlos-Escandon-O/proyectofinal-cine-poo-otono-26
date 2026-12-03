package cinemex.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Funcion {
    private static final int LIMPIEZA_MINUTOS = 20;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private int id;
    private Pelicula pelicula;
    private Sala sala;
    private LocalDateTime fechaHora;
    private IdiomaFuncion idioma;
    private FormatoFuncion formato;
    private BigDecimal precioBase;
    private String cineNombre;

    public Funcion() {
    }

    public Funcion(int id, Pelicula pelicula, Sala sala, LocalDateTime fechaHora,
                   IdiomaFuncion idioma, FormatoFuncion formato, BigDecimal precioBase) {
        this.id = id;
        this.pelicula = pelicula;
        this.sala = sala;
        this.fechaHora = fechaHora;
        this.idioma = idioma;
        this.formato = formato;
        this.precioBase = precioBase;
    }

    public LocalDateTime getFin() {
        int duracion = pelicula == null ? 90 : pelicula.getDuracion();
        return fechaHora.plusMinutes(duracion + LIMPIEZA_MINUTOS);
    }

    public boolean seTraslapaCon(LocalDateTime inicio, int duracionMinutos) {
        LocalDateTime fin = inicio.plusMinutes(duracionMinutos + LIMPIEZA_MINUTOS);
        return fechaHora.isBefore(fin) && inicio.isBefore(getFin());
    }

    public BigDecimal calcularPrecio(TipoBoleto tipo) {
        return precioBase.multiply(tipo.getFactor()).setScale(2, RoundingMode.HALF_UP);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Pelicula getPelicula() { return pelicula; }
    public void setPelicula(Pelicula pelicula) { this.pelicula = pelicula; }
    public Sala getSala() { return sala; }
    public void setSala(Sala sala) { this.sala = sala; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public IdiomaFuncion getIdioma() { return idioma; }
    public void setIdioma(IdiomaFuncion idioma) { this.idioma = idioma; }
    public FormatoFuncion getFormato() { return formato; }
    public void setFormato(FormatoFuncion formato) { this.formato = formato; }
    public BigDecimal getPrecioBase() { return precioBase; }
    public void setPrecioBase(BigDecimal precioBase) { this.precioBase = precioBase; }
    public String getCineNombre() { return cineNombre; }
    public void setCineNombre(String cineNombre) { this.cineNombre = cineNombre; }

    @Override
    public String toString() {
        return (fechaHora == null ? "" : fechaHora.format(FORMATO)) + " - "
                + (pelicula == null ? "" : pelicula.getTitulo());
    }
}
