package pe.edu.upeu.pago.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

// Medio de pago ya validado. La reserva viaja con el token, nunca con los datos de la tarjeta.
@Entity
@Table(name = "tokens_pago")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenPago {

    @Id
    @Column(length = 40)
    private String token;

    @Column(name = "id_cliente", nullable = false, length = 36)
    private String idCliente;

    // TARJETA o YAPE
    @Column(nullable = false, length = 20)
    private String metodo;

    // Medio enmascarado, por ejemplo "Visa •••• 1111" o "Yape •••• 321"
    @Column(nullable = false, length = 40)
    private String medio;

    // Resultado que dará el cobro (en modo de prueba lo deciden las tarjetas de prueba)
    @Column(nullable = false)
    private boolean aprobado;

    @Column(name = "motivo_rechazo", length = 120)
    private String motivoRechazo;

    // Un token se usa una sola vez
    @Column(nullable = false)
    private boolean usado;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;
}
