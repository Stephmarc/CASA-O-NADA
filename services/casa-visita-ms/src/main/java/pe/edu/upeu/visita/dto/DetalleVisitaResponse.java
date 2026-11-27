package pe.edu.upeu.visita.dto;

import lombok.*;

import java.time.LocalTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleVisitaResponse {
    private Long idPropiedad;
    private String nombrePropiedad;
    private String direccion;
    private LocalTime hora;
}
