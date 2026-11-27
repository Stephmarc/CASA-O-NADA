package pe.edu.upeu.visita.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "visitas")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Visita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // sub del JWT del cliente que agenda la visita
    @Column(name = "id_cliente", nullable = false, length = 36)
    private String idCliente;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoVisita estado;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @OneToMany(mappedBy = "visita", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DetalleVisita> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleVisita detalle) {
        detalle.setVisita(this);
        detalles.add(detalle);
    }
}
