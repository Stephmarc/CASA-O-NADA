package pe.edu.upeu.visita.service;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pe.edu.upeu.visita.client.PropiedadClient;
import pe.edu.upeu.visita.dto.PropiedadDto;
import pe.edu.upeu.visita.exception.ServicioNoDisponibleException;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PropiedadConsultaService {

    private final PropiedadClient propiedadClient;

    // Vacío si la propiedad no existe; excepción si propiedad-ms no responde (Circuit Breaker)
    @CircuitBreaker(name = "propiedad", fallbackMethod = "propiedadNoDisponible")
    public Optional<PropiedadDto> consultar(Long idPropiedad) {
        try {
            return Optional.of(propiedadClient.findById(idPropiedad));
        } catch (FeignException.NotFound ex) {
            return Optional.empty();
        }
    }

    public Optional<PropiedadDto> propiedadNoDisponible(Long idPropiedad, Throwable ex) {
        log.warn("[PROPIEDAD] Fallback activado para idPropiedad {}. Motivo: {}", idPropiedad, ex.getMessage());
        throw new ServicioNoDisponibleException("El catálogo de propiedades no responde. Intenta en unos minutos.");
    }
}
