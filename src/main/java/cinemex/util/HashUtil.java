package cinemex.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class HashUtil {
    private static final int ITERACIONES = 120_000;
    private static final int BITS = 256;
    private static final int BYTES_SAL = 16;

    private HashUtil() {
    }

    public static String hash(String contrasena) {
        try {
            byte[] sal = new byte[BYTES_SAL];
            new SecureRandom().nextBytes(sal);
            byte[] derivada = derivar(contrasena, sal);
            return Base64.getEncoder().encodeToString(sal) + ":"
                    + Base64.getEncoder().encodeToString(derivada);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el hash de la contrasena", e);
        }
    }

    public static boolean verificar(String contrasena, String guardado) {
        if (contrasena == null || guardado == null || !guardado.contains(":")) {
            return false;
        }
        try {
            String[] partes = guardado.split(":", 2);
            byte[] sal = Base64.getDecoder().decode(partes[0]);
            byte[] esperado = Base64.getDecoder().decode(partes[1]);
            return MessageDigest.isEqual(esperado, derivar(contrasena, sal));
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] derivar(String contrasena, byte[] sal) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(contrasena.toCharArray(), sal, ITERACIONES, BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
