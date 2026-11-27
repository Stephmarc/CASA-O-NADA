package pe.edu.upeu.visita.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.visita.dto.*;
import pe.edu.upeu.visita.entity.DetalleVisita;
import pe.edu.upeu.visita.entity.EstadoVisita;
import pe.edu.upeu.visita.entity.Visita;
import pe.edu.upeu.visita.exception.ReglaNegocioException;
import pe.edu.upeu.visita.exception.ResourceNotFoundException;
import pe.edu.upeu.visita.repository.DetalleVisitaRepository;
import pe.edu.upeu.visita.repository.VisitaRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

/**
 * Reglas de negocio de una visita:
 * 1. Se agenda con al menos un día de anticipación.
 * 2. Entre 1 y 3 propiedades, sin repetir.
 * 3. Horario de atención de 09:00 a 17:00, en punto o y media.
 * 4. Al menos una hora entre una propiedad y la siguiente (tiempo de traslado).
 * 5. Cada propiedad debe existir, estar publicada y disponible (se consulta a casa-propiedad-ms).
 * 6. Un cliente solo puede tener una visita programada por día.
 * 7. Solo el dueño ve o cancela su visita, y solo hasta el día anterior.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VisitaServiceImpl implements VisitaService {

    static final ZoneId ZONA = ZoneId.of("America/Lima");
    static final int MAX_PROPIEDADES = 3;
    static final LocalTime HORA_INICIO = LocalTime.of(9, 0);
    static final LocalTime HORA_FIN = LocalTime.of(17, 0);
    static final Duration SEPARACION_MINIMA = Duration.ofHours(1);

    private final VisitaRepository visitaRepository;
    private final DetalleVisitaRepository detalleVisitaRepository;
    private final PropiedadConsultaService propiedadConsultaService;

    @Override
    @Transactional
    public VisitaResponse crear(VisitaRequest request, String idCliente) {
        validarFecha(request.getFecha());
        validarDetalles(request.getDetalles());
        if (visitaRepository.existsByIdClienteAndFechaAndEstado(idCliente, request.getFecha(), EstadoVisita.PROGRAMADA)) {
            throw new ReglaNegocioException("Ya tienes una visita programada ese día. Agrega las propiedades a esa visita o elige otra fecha.");
        }

        Visita visita = Visita.builder()
                .idCliente(idCliente)
                .fecha(request.getFecha())
                .estado(EstadoVisita.PROGRAMADA)
                .fechaRegistro(LocalDateTime.now(ZONA))
                .build();

        for (DetalleVisitaRequest item : request.getDetalles()) {
            PropiedadDto propiedad = propiedadConsultaService.consultar(item.getIdPropiedad())
                    .orElseThrow(() -> new ReglaNegocioException("La propiedad " + item.getIdPropiedad() + " no existe."));
            if (!Boolean.TRUE.equals(propiedad.getActivo()) || propiedad.getStock() == null || propiedad.getStock() < 1) {
                throw new ReglaNegocioException("La propiedad \"" + propiedad.getNombre() + "\" ya no está disponible para visitas.");
            }
            visita.agregarDetalle(DetalleVisita.builder()
                    .idPropiedad(propiedad.getId())
                    .nombrePropiedad(propiedad.getNombre())
                    .direccion(propiedad.getDireccion() + ", " + propiedad.getCiudad())
                    .idVendedor(propiedad.getIdVendedor())
                    .hora(item.getHora())
                    .build());
        }

        Visita guardada = visitaRepository.save(visita);
        log.info("component=service visitaId={} fecha={} propiedades={} status=created",
                guardada.getId(), guardada.getFecha(), guardada.getDetalles().size());
        return toResponse(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VisitaResponse> listar(String idCliente) {
        return visitaRepository.findByIdClienteOrderByFechaDesc(idCliente).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VisitaResponse obtener(Long id, String idCliente) {
        return toResponse(buscarDelCliente(id, idCliente));
    }

    @Override
    @Transactional
    public VisitaResponse cancelar(Long id, String idCliente) {
        Visita visita = buscarDelCliente(id, idCliente);
        if (visita.getEstado() == EstadoVisita.CANCELADA) {
            throw new ReglaNegocioException("La visita ya estaba cancelada.");
        }
        if (!visita.getFecha().isAfter(hoy())) {
            throw new ReglaNegocioException("Solo puedes cancelar una visita hasta el día anterior.");
        }
        visita.setEstado(EstadoVisita.CANCELADA);
        log.info("component=service visitaId={} status=cancelled", visita.getId());
        return toResponse(visita);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgendaResponse> agendaDelVendedor(String idVendedor) {
        return detalleVisitaRepository.buscarAgenda(idVendedor, hoy()).stream()
                .map(d -> AgendaResponse.builder()
                        .visitaId(d.getVisita().getId())
                        .fecha(d.getVisita().getFecha())
                        .hora(d.getHora())
                        .idPropiedad(d.getIdPropiedad())
                        .nombrePropiedad(d.getNombrePropiedad())
                        .direccion(d.getDireccion())
                        .build())
                .toList();
    }

    // --- Reglas ---

    private void validarFecha(LocalDate fecha) {
        if (!fecha.isAfter(hoy())) {
            throw new ReglaNegocioException("La visita se agenda con al menos un día de anticipación.");
        }
    }

    private void validarDetalles(List<DetalleVisitaRequest> detalles) {
        if (detalles.size() > MAX_PROPIEDADES) {
            throw new ReglaNegocioException("Puedes visitar como máximo " + MAX_PROPIEDADES + " propiedades por día.");
        }
        if (new HashSet<>(detalles.stream().map(DetalleVisitaRequest::getIdPropiedad).toList()).size() != detalles.size()) {
            throw new ReglaNegocioException("No repitas la misma propiedad en una visita.");
        }
        for (DetalleVisitaRequest d : detalles) {
            boolean fueraDeHorario = d.getHora().isBefore(HORA_INICIO) || d.getHora().isAfter(HORA_FIN);
            boolean minutoInvalido = d.getHora().getMinute() != 0 && d.getHora().getMinute() != 30;
            if (fueraDeHorario || minutoInvalido) {
                throw new ReglaNegocioException("Las visitas son de 09:00 a 17:00, en punto o y media.");
            }
        }
        List<LocalTime> horas = detalles.stream().map(DetalleVisitaRequest::getHora).sorted(Comparator.naturalOrder()).toList();
        for (int i = 1; i < horas.size(); i++) {
            if (Duration.between(horas.get(i - 1), horas.get(i)).compareTo(SEPARACION_MINIMA) < 0) {
                throw new ReglaNegocioException("Deja al menos una hora entre una propiedad y la siguiente.");
            }
        }
    }

    // --- Apoyo ---

    // Ajena o inexistente responden igual (404): no se revela que la visita de otro existe
    private Visita buscarDelCliente(Long id, String idCliente) {
        return visitaRepository.findById(id)
                .filter(v -> v.getIdCliente().equals(idCliente))
                .orElseThrow(() -> new ResourceNotFoundException("Visita no encontrada: " + id));
    }

    private LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    private VisitaResponse toResponse(Visita visita) {
        return VisitaResponse.builder()
                .id(visita.getId())
                .fecha(visita.getFecha())
                .estado(visita.getEstado().name())
                .fechaRegistro(visita.getFechaRegistro())
                .detalles(visita.getDetalles().stream()
                        .sorted(Comparator.comparing(DetalleVisita::getHora))
                        .map(d -> DetalleVisitaResponse.builder()
                                .idPropiedad(d.getIdPropiedad())
                                .nombrePropiedad(d.getNombrePropiedad())
                                .direccion(d.getDireccion())
                                .hora(d.getHora())
                                .build())
                        .toList())
                .build();
    }
}
