package pe.edu.upeu.pago.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Datos que escribe el cliente en el formulario de tarjeta
public record TarjetaRequest(
        @NotBlank String numero,
        @NotBlank String titular,
        @NotNull Integer mesVencimiento,
        @NotNull Integer anioVencimiento,
        @NotBlank String cvv) {
}
