package pe.edu.upeu.visita.exception;

// Se lanza cuando casa-propiedad-ms no responde (Circuit Breaker abierto o error de red)
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
