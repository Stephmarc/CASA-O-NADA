package pe.edu.upeu.pago.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.pago.dto.TarjetaRequest;
import pe.edu.upeu.pago.dto.TokenPagoResponse;
import pe.edu.upeu.pago.dto.YapeRequest;
import pe.edu.upeu.pago.service.TokenPagoService;

// Paso 1 del pago: el cliente valida su tarjeta o Yape y recibe un token para la reserva
@RestController
@RequestMapping("/api/v1/pagos/token")
@RequiredArgsConstructor
public class TokenPagoController {

    private final TokenPagoService tokenPagoService;

    @PostMapping("/tarjeta")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenPagoResponse tarjeta(@Valid @RequestBody TarjetaRequest request, @AuthenticationPrincipal Jwt jwt) {
        return tokenPagoService.tokenizarTarjeta(request, jwt.getSubject());
    }

    @PostMapping("/yape")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenPagoResponse yape(@Valid @RequestBody YapeRequest request, @AuthenticationPrincipal Jwt jwt) {
        return tokenPagoService.tokenizarYape(request, jwt.getSubject());
    }
}
