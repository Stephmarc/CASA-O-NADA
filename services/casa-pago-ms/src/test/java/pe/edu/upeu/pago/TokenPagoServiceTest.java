package pe.edu.upeu.pago;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.upeu.pago.dto.TarjetaRequest;
import pe.edu.upeu.pago.dto.TokenPagoResponse;
import pe.edu.upeu.pago.dto.YapeRequest;
import pe.edu.upeu.pago.entity.TokenPago;
import pe.edu.upeu.pago.repository.TokenPagoRepository;
import pe.edu.upeu.pago.service.TokenPagoService;

import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class TokenPagoServiceTest {

    private static final int ANIO_FUTURO = Year.now().getValue() + 2;

    private TokenPagoRepository repository;
    private TokenPagoService service;

    @BeforeEach
    void setUp() {
        repository = mock(TokenPagoRepository.class);
        service = new TokenPagoService(repository);
        when(repository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    void tarjetaDePruebaValidaSeAprueba() {
        TokenPagoResponse respuesta = service.tokenizarTarjeta(tarjeta("4111 1111 1111 1111", 12, ANIO_FUTURO, "123"), "yo");

        assertTrue(respuesta.token().startsWith("tok_"));
        assertEquals("Visa •••• 1111", respuesta.medio());
        verify(repository).save(argThat(TokenPago::isAprobado));
    }

    @Test
    void tarjetaTerminadaEn0002TieneFondosInsuficientes() {
        service.tokenizarTarjeta(tarjeta("4000 0000 0000 0002", 12, ANIO_FUTURO, "123"), "yo");
        verify(repository).save(argThat(t -> !t.isAprobado() && t.getMotivoRechazo().equals("Fondos insuficientes")));
    }

    @Test
    void numeroMalEscritoNoPasaLuhn() {
        assertThrows(IllegalArgumentException.class,
                () -> service.tokenizarTarjeta(tarjeta("4111 1111 1111 1112", 12, ANIO_FUTURO, "123"), "yo"));
    }

    @Test
    void tarjetaVencidaSeRechazaAlValidar() {
        assertThrows(IllegalArgumentException.class,
                () -> service.tokenizarTarjeta(tarjeta("4111 1111 1111 1111", 1, 2020, "123"), "yo"));
    }

    @Test
    void cvvDebeTenerTresOCuatroDigitos() {
        assertThrows(IllegalArgumentException.class,
                () -> service.tokenizarTarjeta(tarjeta("4111 1111 1111 1111", 12, ANIO_FUTURO, "12"), "yo"));
    }

    @Test
    void yapeConCelularValidoSeAprueba() {
        TokenPagoResponse respuesta = service.tokenizarYape(new YapeRequest("987654321", "123456"), "yo");
        assertEquals("Yape •••• 321", respuesta.medio());
    }

    @Test
    void yapeConCelularInvalidoSeRechazaAlValidar() {
        assertThrows(IllegalArgumentException.class, () -> service.tokenizarYape(new YapeRequest("12345", "123456"), "yo"));
    }

    private static TarjetaRequest tarjeta(String numero, int mes, int anio, String cvv) {
        return new TarjetaRequest(numero, "ANA PEREZ", mes, anio, cvv);
    }
}
