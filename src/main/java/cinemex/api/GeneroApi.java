package cinemex.api;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Genero de una pelicula: la API de Cinemex lo devuelve como texto. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeneroApi {
    @JsonProperty("id")
    private int id;
    @JsonProperty("nombre")
    private String nombre;

    public GeneroApi() {
    }

    /** La API de Cinemex devuelve los generos como arreglo de cadenas. */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public GeneroApi(String nombre) {
        this.nombre = nombre;
    }

    public GeneroApi(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
}
