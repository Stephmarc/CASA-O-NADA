package pe.edu.upeu.visita.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitaResponse {
    private Long id;
    private LocalDate fecha;
    private String estado;
    private LocalDateTime fechaRegistro;
    private List<DetalleVisitaResponse> detalles;
}
