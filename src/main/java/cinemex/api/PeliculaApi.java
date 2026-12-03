package cinemex.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Pelicula devuelta por la API de Cinemex. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PeliculaApi {
    @JsonProperty("id")
    private int id;
    @JsonProperty("titulo")
    private String titulo;
    @JsonProperty("sinopsis")
    private String sinopsis;
    @JsonProperty("fechaEstreno")
    private String fechaEstreno;
    @JsonProperty("cartel")
    private String posterPath;
    @JsonProperty("generos")
    private List<GeneroApi> generos;
    @JsonProperty("duracion")
    private int duracion;
    @JsonProperty("calificacion")
    private double calificacion;
    @JsonProperty("clasificacion")
    private String clasificacion;
    @JsonProperty("estado")
    private String estado;
    @JsonProperty("creditos")
    private CreditosApi credits;

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getSinopsis() { return sinopsis; }
    public String getFechaEstreno() { return fechaEstreno; }
    public String getPosterPath() { return posterPath; }
    public List<GeneroApi> getGeneros() { return generos; }
    public int getDuracion() { return duracion; }
    public double getCalificacion() { return calificacion; }
    public String getClasificacion() { return clasificacion; }
    public String getEstado() { return estado; }
    public boolean isAdulto() {
        if (clasificacion == null) {
            return false;
        }
        return clasificacion.equalsIgnoreCase("R") || clasificacion.equalsIgnoreCase("NC-17")
                || clasificacion.equalsIgnoreCase("D");
    }
    public CreditosApi getCredits() { return credits; }

    public String getDirector() {
        return credits == null ? null : credits.getDirector();
    }

    public String getGeneroPrincipal() {
        if (generos != null && !generos.isEmpty() && generos.get(0) != null) {
            return generos.get(0).getNombre();
        }
        return "General";
    }

    @Override
    public String toString() {
        return titulo == null ? "(sin titulo)" : titulo;
    }
}
