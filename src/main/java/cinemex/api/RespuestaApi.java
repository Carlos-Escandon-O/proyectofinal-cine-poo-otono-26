package cinemex.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Pagina devuelta por la API de Cinemex. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RespuestaApi<T> {
    @JsonProperty("pagina")
    private int page;
    @JsonProperty("peliculas")
    private List<T> resultados;
    @JsonProperty("totalPaginas")
    private int paginasTotales;

    public RespuestaApi() {
    }

    public RespuestaApi(int page, List<T> resultados, int paginasTotales) {
        this.page = page;
        this.resultados = resultados;
        this.paginasTotales = paginasTotales;
    }

    public int getPage() { return page; }
    public List<T> getResultados() { return resultados; }
    public int getPaginasTotales() { return paginasTotales; }
}
