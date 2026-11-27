package pe.edu.upeu.visita.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

// Una fila de la agenda del vendedor: qué propiedad suya se visitará, qué día y a qué hora
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgendaResponse {
    private Long visitaId;
    private LocalDate fecha;
    private LocalTime hora;
    private Long idPropiedad;
    private String nombrePropiedad;
    private String direccion;
}
