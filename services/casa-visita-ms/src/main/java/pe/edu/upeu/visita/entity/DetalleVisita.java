package pe.edu.upeu.visita.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;

@Entity
@Table(name = "detalle_visitas")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DetalleVisita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "visita_id", nullable = false)
    private Visita visita;

    @Column(name = "id_propiedad", nullable = false)
    private Long idPropiedad;

    // Se copian del catálogo al agendar, para no depender de propiedad-ms al listar
    @Column(name = "nombre_propiedad", nullable = false, length = 100)
    private String nombrePropiedad;

    @Column(length = 200)
    private String direccion;

    // Vendedor dueño de la propiedad: así puede ver su agenda de visitas
    @Column(name = "id_vendedor", length = 36)
    private String idVendedor;

    @Column(nullable = false)
    private LocalTime hora;
}
