package pe.edu.upeu.pago.dto;

import jakarta.validation.constraints.NotBlank;

// Celular de Yape y el código de aprobación de 6 dígitos que muestra la app
public record YapeRequest(
        @NotBlank String celular,
        @NotBlank String codigo) {
}
