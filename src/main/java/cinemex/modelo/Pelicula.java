package cinemex.modelo;

import java.util.Objects;

public class Pelicula {
    private int id;
    private Integer idApi;
    private String titulo;
    private String sinopsis;
    private int duracion;
    private String genero;
    private String director;
    private Clasificacion clasificacion;
    private EstatusPelicula estatus;
    private String posterPath;

    public Pelicula() {
    }

    public Pelicula(int id, Integer idApi, String titulo, String sinopsis, int duracion,
                    String genero, String director, Clasificacion clasificacion,
                    EstatusPelicula estatus, String posterPath) {
        this.id = id;
        this.idApi = idApi;
        this.titulo = titulo;
        this.sinopsis = sinopsis;
        this.duracion = duracion;
        this.genero = genero;
        this.director = director;
        this.clasificacion = clasificacion;
        this.estatus = estatus;
        this.posterPath = posterPath;
    }

    public boolean estaEnCartelera() {
        return estatus == EstatusPelicula.EN_CARTELERA;
    }

    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String busqueda = texto.toLowerCase();
        return contiene(titulo, busqueda) || contiene(genero, busqueda)
                || (clasificacion != null && clasificacion.name().toLowerCase().contains(busqueda));
    }

    private boolean contiene(String valor, String busqueda) {
        return valor != null && valor.toLowerCase().contains(busqueda);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getIdApi() { return idApi; }
    public void setIdApi(Integer idApi) { this.idApi = idApi; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getSinopsis() { return sinopsis; }
    public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }
    public int getDuracion() { return duracion; }
    public void setDuracion(int duracion) { this.duracion = duracion; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }
    public Clasificacion getClasificacion() { return clasificacion; }
    public void setClasificacion(Clasificacion clasificacion) { this.clasificacion = clasificacion; }
    public EstatusPelicula getEstatus() { return estatus; }
    public void setEstatus(EstatusPelicula estatus) { this.estatus = estatus; }
    public String getPosterPath() { return posterPath; }
    public void setPosterPath(String posterPath) { this.posterPath = posterPath; }

    @Override
    public String toString() {
        return titulo == null ? "(sin titulo)" : titulo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pelicula other)) return false;
        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
