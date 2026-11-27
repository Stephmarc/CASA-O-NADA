package pe.edu.upeu.pago.dto;

// Lo que recibe la pantalla: el token para la reserva y el medio enmascarado para mostrarlo
public record TokenPagoResponse(String token, String metodo, String medio) {
}
