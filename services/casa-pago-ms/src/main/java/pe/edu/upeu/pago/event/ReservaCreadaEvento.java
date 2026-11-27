package pe.edu.upeu.pago.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservaCreadaEvento {

    private String tipoEvento;
    private Long reservaId;
    private String idCliente;
    private BigDecimal total;
    private String metodoPago;
    // Token del medio de pago validado por pago-ms (nunca los datos de la tarjeta)
    private String tokenPago;
    private String origen;
    private Long timestamp;
}
