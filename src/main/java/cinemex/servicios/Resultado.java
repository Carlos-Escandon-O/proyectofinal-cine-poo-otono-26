package cinemex.servicios;

public final class Resultado {
    private final boolean ok;
    private final String mensaje;
    private final Object dato;

    private Resultado(boolean ok, String mensaje, Object dato) {
        this.ok = ok;
        this.mensaje = mensaje;
        this.dato = dato;
    }

    public static Resultado exito(String mensaje) {
        return new Resultado(true, mensaje, null);
    }

    public static Resultado exito(String mensaje, Object dato) {
        return new Resultado(true, mensaje, dato);
    }

    public static Resultado error(String mensaje) {
        return new Resultado(false, mensaje, null);
    }

    public boolean isOk() { return ok; }
    public String getMensaje() { return mensaje; }

    @SuppressWarnings("unchecked")
    public <T> T getDato() {
        return (T) dato;
    }
}
