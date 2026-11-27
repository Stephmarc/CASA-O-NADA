package pe.edu.upeu.pago;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.upeu.pago.entity.Pago;
import pe.edu.upeu.pago.entity.TokenPago;
import pe.edu.upeu.pago.event.ReservaCreadaEvento;
import pe.edu.upeu.pago.exception.ResourceNotFoundException;
import pe.edu.upeu.pago.mapper.PagoMapper;
import pe.edu.upeu.pago.messaging.PagoEventosProducer;
import pe.edu.upeu.pago.repository.PagoRepository;
import pe.edu.upeu.pago.repository.TokenPagoRepository;
import pe.edu.upeu.pago.service.PagoServiceImpl;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class PagoServiceTest {

    private PagoRepository pagoRepository;
    private TokenPagoRepository tokenPagoRepository;
    private PagoEventosProducer producer;
    private PagoServiceImpl service;

    @BeforeEach
    void setUp() {
        pagoRepository = mock(PagoRepository.class);
        tokenPagoRepository = mock(TokenPagoRepository.class);
        producer = mock(PagoEventosProducer.class);
        service = new PagoServiceImpl(pagoRepository, tokenPagoRepository, producer, mock(PagoMapper.class));
        when(pagoRepository.findByReservaId(1L)).thenReturn(Optional.empty());
        when(pagoRepository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    void eventoDuplicadoNoGeneraOtroPago() {
        when(pagoRepository.findByReservaId(1L)).thenReturn(Optional.of(new Pago()));
        service.procesar(evento("tok_1"));
        verify(pagoRepository, never()).save(any());
        verifyNoInteractions(producer);
    }

    @Test
    void pagoAjenoNoSeExpone() {
        when(pagoRepository.findById(1L)).thenReturn(Optional.of(Pago.builder().idCliente("otro").build()));
        assertThrows(ResourceNotFoundException.class, () -> service.obtener(1L, "yo"));
    }

    @Test
    void tokenAprobadoPublicaPagoValidadoYQuedaUsado() {
        TokenPago token = token("yo", true, null);
        when(tokenPagoRepository.findById("tok_1")).thenReturn(Optional.of(token));

        service.procesar(evento("tok_1"));

        assertTrue(token.isUsado());
        verify(producer).publicarTrasCommit(argThat(e -> e.getTipoEvento().equals("pago.validado")));
        verify(pagoRepository).save(argThat(p -> p.getMedio().equals("Visa •••• 1111")));
    }

    @Test
    void fondosInsuficientesPublicaPagoFallidoConMotivo() {
        when(tokenPagoRepository.findById("tok_1")).thenReturn(Optional.of(token("yo", false, "Fondos insuficientes")));

        service.procesar(evento("tok_1"));

        verify(pagoRepository).save(argThat(p -> "Fondos insuficientes".equals(p.getMotivoRechazo())));
        verify(producer).publicarTrasCommit(argThat(e -> e.getTipoEvento().equals("pago.fallido")));
    }

    @Test
    void tokenDeOtroClienteSeRechaza() {
        when(tokenPagoRepository.findById("tok_1")).thenReturn(Optional.of(token("otro", true, null)));

        service.procesar(evento("tok_1"));

        verify(producer).publicarTrasCommit(argThat(e -> e.getTipoEvento().equals("pago.fallido")));
    }

    @Test
    void tokenYaUsadoSeRechaza() {
        TokenPago token = token("yo", true, null);
        token.setUsado(true);
        when(tokenPagoRepository.findById("tok_1")).thenReturn(Optional.of(token));

        service.procesar(evento("tok_1"));

        verify(producer).publicarTrasCommit(argThat(e -> e.getTipoEvento().equals("pago.fallido")));
    }

    // --- datos de prueba ---

    private static ReservaCreadaEvento evento(String token) {
        return ReservaCreadaEvento.builder()
                .tipoEvento("reserva.creada").reservaId(1L).idCliente("yo")
                .total(BigDecimal.TEN).metodoPago("TARJETA").tokenPago(token)
                .build();
    }

    private static TokenPago token(String idCliente, boolean aprobado, String motivo) {
        return TokenPago.builder().token("tok_1").idCliente(idCliente).metodo("TARJETA")
                .medio("Visa •••• 1111").aprobado(aprobado).motivoRechazo(motivo).build();
    }
}
