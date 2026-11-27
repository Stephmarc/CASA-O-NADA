package pe.edu.upeu.pago.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.pago.dto.PagoResponse;
import pe.edu.upeu.pago.entity.EstadoPago;
import pe.edu.upeu.pago.entity.Pago;
import pe.edu.upeu.pago.entity.TokenPago;
import pe.edu.upeu.pago.event.ReservaCreadaEvento;
import pe.edu.upeu.pago.event.PagoValidadoEvento;
import pe.edu.upeu.pago.exception.ResourceNotFoundException;
import pe.edu.upeu.pago.mapper.PagoMapper;
import pe.edu.upeu.pago.messaging.PagoEventosProducer;
import pe.edu.upeu.pago.repository.PagoRepository;
import pe.edu.upeu.pago.repository.TokenPagoRepository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;

@Slf4j
@Service
@RequiredArgsConstructor
public class PagoServiceImpl implements PagoService {

    private static final String PAGO_VALIDADO = "pago.validado";

    private final PagoRepository pagoRepository;
    private final TokenPagoRepository tokenPagoRepository;
    private final PagoEventosProducer producer;
    private final PagoMapper pagoMapper;

    @Value("${spring.application.name}")
    private String nombreServicio;

    private static final String PAGO_FALLIDO = "pago.fallido";

    @Override
    @Transactional
    public void procesar(ReservaCreadaEvento reserva) {
        if (pagoRepository.findByReservaId(reserva.getReservaId()).isPresent()) {
            log.warn("component=processor reservaId={} status=ignored motivo=\"pago ya procesado (evento duplicado)\"",
                    reserva.getReservaId());
            return;
        }

        // El token debe existir, ser del mismo cliente y no haberse usado antes
        TokenPago token = Optional.ofNullable(reserva.getTokenPago())
                .flatMap(tokenPagoRepository::findById)
                .filter(t -> !t.isUsado() && t.getIdCliente().equals(reserva.getIdCliente()))
                .orElse(null);
        boolean rechazado = token == null || !token.isAprobado();
        String motivo = token == null ? "Medio de pago no válido" : token.getMotivoRechazo();
        if (token != null) {
            token.setUsado(true);
        }
        EstadoPago estadoResultante = rechazado ? EstadoPago.FALLIDO : EstadoPago.VALIDADO;

        Pago pago;
        try {
            pago = pagoRepository.save(Pago.builder()
                    .reservaId(reserva.getReservaId())
                    .idCliente(reserva.getIdCliente())
                    .monto(reserva.getTotal())
                    .metodoPago(reserva.getMetodoPago())
                    .estado(estadoResultante)
                    .fechaPago(LocalDateTime.now())
                    .medio(token == null ? reserva.getMetodoPago() : token.getMedio())
                    .motivoRechazo(rechazado ? motivo : null)
                    .build());
        } catch (DataIntegrityViolationException ex) {
            log.warn("component=processor reservaId={} status=ignored motivo=\"pago ya procesado (condicion de carrera)\"",
                    reserva.getReservaId());
            return;
        }

        String tipoEventoResultante = rechazado ? PAGO_FALLIDO : PAGO_VALIDADO;
        producer.publicarTrasCommit(PagoValidadoEvento.builder()
                .tipoEvento(tipoEventoResultante)
                .reservaId(pago.getReservaId())
                .monto(pago.getMonto())
                .estado(pago.getEstado().name())
                .origen(nombreServicio)
                .timestamp(Instant.now().toEpochMilli())
                .build());

        log.info("component=processor reservaId={} estado={} status=processed", pago.getReservaId(), pago.getEstado());
    }

    @Override
    public List<PagoResponse> listar() {
        return pagoRepository.findAll().stream()
                .map(pagoMapper::toResponse)
                .toList();
    }

    @Override
    public PagoResponse obtener(Long id, String idCliente) {
        return pagoRepository.findById(id)
                .filter(p -> idCliente.equals(p.getIdCliente()))
                .map(pagoMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Pago no encontrado: " + id));
    }

    @Override
    public Optional<PagoResponse> buscarPorReserva(Long reservaId, String idCliente) {
        return pagoRepository.findByReservaId(reservaId)
                .filter(p -> idCliente.equals(p.getIdCliente()))
                .map(pagoMapper::toResponse);
    }
}
