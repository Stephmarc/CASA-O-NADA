package pe.edu.upeu.visita.exception;

// Se lanza cuando la visita no cumple una regla de negocio (fecha, horario, cantidad, disponibilidad...)
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
