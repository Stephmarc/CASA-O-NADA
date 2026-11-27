package pe.edu.upeu.visita.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.visita.dto.AgendaResponse;
import pe.edu.upeu.visita.dto.VisitaRequest;
import pe.edu.upeu.visita.dto.VisitaResponse;
import pe.edu.upeu.visita.service.VisitaService;

import java.util.List;

// El cliente y el vendedor siempre salen del token (sub), nunca del cuerpo de la petición
@RestController
@RequestMapping("/api/v1/visitas")
@RequiredArgsConstructor
public class VisitaController {

    private final VisitaService visitaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VisitaResponse crear(@Valid @RequestBody VisitaRequest request, @AuthenticationPrincipal Jwt jwt) {
        return visitaService.crear(request, jwt.getSubject());
    }

    @GetMapping
    public List<VisitaResponse> listar(@AuthenticationPrincipal Jwt jwt) {
        return visitaService.listar(jwt.getSubject());
    }

    @GetMapping("/{id}")
    public VisitaResponse obtener(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return visitaService.obtener(id, jwt.getSubject());
    }

    @PatchMapping("/{id}/cancelar")
    public VisitaResponse cancelar(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return visitaService.cancelar(id, jwt.getSubject());
    }

    @GetMapping("/agenda")
    public List<AgendaResponse> agenda(@AuthenticationPrincipal Jwt jwt) {
        return visitaService.agendaDelVendedor(jwt.getSubject());
    }
}
