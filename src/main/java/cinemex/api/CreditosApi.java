package cinemex.api;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Creditos de la API: solo se necesita el director. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CreditosApi {
    @JsonProperty("crew")
    private List<Persona> crew;

    public String getDirector() {
        if (crew == null) {
            return null;
        }
        return crew.stream()
                .filter(p -> "Director".equalsIgnoreCase(p.job))
                .map(p -> p.nombre)
                .filter(n -> n != null && !n.isBlank())
                .findFirst()
                .orElse(null);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static final class Persona {
        @JsonProperty("job")
        private String job;
        @JsonProperty("name")
        private String nombre;
    }
}
