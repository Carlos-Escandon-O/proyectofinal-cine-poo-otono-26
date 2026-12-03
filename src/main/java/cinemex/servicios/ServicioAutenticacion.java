package cinemex.servicios;

import cinemex.dao.UsuarioDAO;
import cinemex.modelo.Administrador;
import cinemex.modelo.Cliente;
import cinemex.modelo.Usuario;
import cinemex.util.HashUtil;

import java.sql.SQLException;

public class ServicioAutenticacion {
    private final UsuarioDAO dao = new UsuarioDAO();
    private Usuario usuarioActual;

    public Resultado registrar(String nombre, String correo, String contrasena) {
        if (nombre == null || nombre.isBlank()) return Resultado.error("Escribe tu nombre.");
        if (correo == null || !correo.contains("@")) return Resultado.error("Escribe un correo valido.");
        if (contrasena == null || contrasena.length() < 6) return Resultado.error("La contrasena debe tener al menos 6 caracteres.");
        try {
            if (dao.buscarPorCorreo(correo.trim()) != null) {
                return Resultado.error("Ya existe una cuenta con ese correo.");
            }
            Cliente cliente = new Cliente(0, nombre.trim(), correo.trim(), HashUtil.hash(contrasena));
            cliente.setId(dao.insertarCliente(cliente));
            usuarioActual = cliente;
            return Resultado.exito("Cuenta creada. Bienvenido/a " + cliente.getNombre() + ".", cliente);
        } catch (SQLException e) {
            return Resultado.error("No se pudo registrar. Revisa la conexion a MySQL.");
        }
    }

    public Resultado iniciarSesion(String correo, String contrasena) {
        if (correo == null || correo.isBlank()) return Resultado.error("Escribe tu correo.");
        try {
            Usuario usuario = dao.buscarPorCorreo(correo.trim());
            if (usuario == null || !usuario.validarCredenciales(contrasena)) {
                return Resultado.error("Correo o contrasena incorrectos.");
            }
            usuarioActual = usuario;
            return Resultado.exito("Hola, " + usuario.getNombre() + ".", usuario);
        } catch (SQLException e) {
            return Resultado.error("No se pudo iniciar sesion. Revisa la conexion a MySQL.");
        }
    }

    public void cerrarSesion() {
        usuarioActual = null;
    }

    public Usuario getUsuarioActual() { return usuarioActual; }
    public boolean haySesion() { return usuarioActual != null; }
    public boolean esAdministrador() { return usuarioActual instanceof Administrador; }
    public Cliente getClienteActual() { return usuarioActual instanceof Cliente c ? c : null; }
}
