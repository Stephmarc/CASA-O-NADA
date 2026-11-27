package pe.edu.upeu.visita.dto;

import lombok.*;

// Datos de la propiedad que devuelve casa-propiedad-ms (solo los que usa este servicio)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropiedadDto {
    private Long id;
    private String nombre;
    private String direccion;
    private String ciudad;
    private Boolean activo;
    private Integer stock;
    private String idVendedor;
}
