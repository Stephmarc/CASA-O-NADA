package pe.edu.upeu.visita.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleVisitaRequest {

    @NotNull(message = "Indica la propiedad")
    private Long idPropiedad;

    @NotNull(message = "Indica la hora")
    private LocalTime hora;
}
