package pe.edu.upeu.cliente.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.cliente.dto.ClienteRequest;
import pe.edu.upeu.cliente.entity.Cliente;
import pe.edu.upeu.cliente.service.ClienteService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping("/me")
    public Cliente obtener(@AuthenticationPrincipal Jwt jwt) {
        return clienteService.obtener(jwt.getSubject());
    }

    @PutMapping("/me")
    public Cliente guardar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ClienteRequest request) {
        return clienteService.guardar(jwt.getSubject(), request);
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal Jwt jwt) {
        clienteService.eliminar(jwt.getSubject());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Cliente> listar() {
        return clienteService.listar();
    }
}
