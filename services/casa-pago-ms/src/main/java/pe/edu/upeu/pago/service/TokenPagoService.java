package pe.edu.upeu.pago.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.upeu.pago.dto.TarjetaRequest;
import pe.edu.upeu.pago.dto.TokenPagoResponse;
import pe.edu.upeu.pago.dto.YapeRequest;
import pe.edu.upeu.pago.entity.TokenPago;
import pe.edu.upeu.pago.repository.TokenPagoRepository;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.UUID;

/**
 * Valida el medio de pago y entrega un token, como hacen Culqi o Mercado Pago.
 * Modo de prueba (sin pasarela real):
 *   - Tarjeta terminada en 0002 (ej. 4000 0000 0000 0002) se rechaza por fondos insuficientes.
 *   - Cualquier otra tarjeta válida (ej. 4111 1111 1111 1111) se aprueba.
 *   - Yape con código 000000 se rechaza; cualquier otro código de 6 dígitos se aprueba.
 * Cuando se conecte la pasarela real, esta clase es la única que cambia.
 */
@Service
@RequiredArgsConstructor
public class TokenPagoService {

    private static final ZoneId ZONA = ZoneId.of("America/Lima");

    private final TokenPagoRepository tokenPagoRepository;

    public TokenPagoResponse tokenizarTarjeta(TarjetaRequest tarjeta, String idCliente) {
        String numero = tarjeta.numero().replaceAll("\\s", "");
        if (!numero.matches("\\d{13,19}") || !pasaLuhn(numero)) {
            throw new IllegalArgumentException("El número de tarjeta no es válido.");
        }
        if (vencida(tarjeta.mesVencimiento(), tarjeta.anioVencimiento())) {
            throw new IllegalArgumentException("La tarjeta está vencida o la fecha no es válida.");
        }
        if (!tarjeta.cvv().matches("\\d{3,4}")) {
            throw new IllegalArgumentException("El CVV debe tener 3 o 4 dígitos.");
        }

        boolean fondosInsuficientes = numero.endsWith("0002");
        String medio = marca(numero) + " •••• " + numero.substring(numero.length() - 4);
        return guardar(idCliente, "TARJETA", medio, !fondosInsuficientes,
                fondosInsuficientes ? "Fondos insuficientes" : null);
    }

    public TokenPagoResponse tokenizarYape(YapeRequest yape, String idCliente) {
        if (!yape.celular().matches("9\\d{8}")) {
            throw new IllegalArgumentException("El celular debe tener 9 dígitos y empezar con 9.");
        }
        if (!yape.codigo().matches("\\d{6}")) {
            throw new IllegalArgumentException("El código de aprobación tiene 6 dígitos.");
        }
        boolean codigoInvalido = yape.codigo().equals("000000");
        String medio = "Yape •••• " + yape.celular().substring(6);
        return guardar(idCliente, "YAPE", medio, !codigoInvalido,
                codigoInvalido ? "Código de aprobación incorrecto" : null);
    }

    private TokenPagoResponse guardar(String idCliente, String metodo, String medio, boolean aprobado, String motivo) {
        TokenPago token = tokenPagoRepository.save(TokenPago.builder()
                .token("tok_" + UUID.randomUUID().toString().replace("-", "").substring(0, 24))
                .idCliente(idCliente)
                .metodo(metodo)
                .medio(medio)
                .aprobado(aprobado)
                .motivoRechazo(motivo)
                .usado(false)
                .creadoEn(LocalDateTime.now(ZONA))
                .build());
        return new TokenPagoResponse(token.getToken(), metodo, medio);
    }

    // Algoritmo de Luhn: detecta números de tarjeta mal escritos
    private boolean pasaLuhn(String numero) {
        int suma = 0;
        boolean duplicar = false;
        for (int i = numero.length() - 1; i >= 0; i--) {
            int digito = numero.charAt(i) - '0';
            if (duplicar) {
                digito *= 2;
                if (digito > 9) digito -= 9;
            }
            suma += digito;
            duplicar = !duplicar;
        }
        return suma % 10 == 0;
    }

    private boolean vencida(int mes, int anio) {
        if (mes < 1 || mes > 12) return true;
        int anioCompleto = anio < 100 ? 2000 + anio : anio;
        return YearMonth.of(anioCompleto, mes).isBefore(YearMonth.now(ZONA));
    }

    private String marca(String numero) {
        if (numero.startsWith("4")) return "Visa";
        if (numero.matches("5[1-5].*")) return "Mastercard";
        if (numero.matches("3[47].*")) return "American Express";
        return "Tarjeta";
    }
}
