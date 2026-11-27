package pe.edu.upeu.visita;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.edu.upeu.visita.dto.DetalleVisitaRequest;
import pe.edu.upeu.visita.dto.PropiedadDto;
import pe.edu.upeu.visita.dto.VisitaRequest;
import pe.edu.upeu.visita.dto.VisitaResponse;
import pe.edu.upeu.visita.entity.EstadoVisita;
import pe.edu.upeu.visita.entity.Visita;
import pe.edu.upeu.visita.exception.ReglaNegocioException;
import pe.edu.upeu.visita.exception.ResourceNotFoundException;
import pe.edu.upeu.visita.repository.DetalleVisitaRepository;
import pe.edu.upeu.visita.repository.VisitaRepository;
import pe.edu.upeu.visita.service.PropiedadConsultaService;
import pe.edu.upeu.visita.service.VisitaServiceImpl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class VisitaServiceTest {

    private static final LocalDate MANANA = LocalDate.now(ZoneId.of("America/Lima")).plusDays(1);

    private VisitaRepository visitaRepository;
    private PropiedadConsultaService propiedadConsulta;
    private VisitaServiceImpl service;

    @BeforeEach
    void setUp() {
        visitaRepository = mock(VisitaRepository.class);
        propiedadConsulta = mock(PropiedadConsultaService.class);
        service = new VisitaServiceImpl(visitaRepository, mock(DetalleVisitaRepository.class), propiedadConsulta);
        when(visitaRepository.save(any())).thenAnswer(invocacion -> invocacion.getArgument(0));
        when(propiedadConsulta.consultar(anyLong())).thenAnswer(invocacion -> Optional.of(disponible(invocacion.getArgument(0))));
    }

    @Test
    void creaUnaVisitaValidaConSusPropiedadesOrdenadasPorHora() {
        VisitaResponse visita = service.crear(solicitud(MANANA, detalle(2L, 15, 0), detalle(1L, 10, 0)), "cliente");

        assertEquals("PROGRAMADA", visita.getEstado());
        assertEquals(2, visita.getDetalles().size());
        assertEquals(LocalTime.of(10, 0), visita.getDetalles().get(0).getHora());
    }

    @Test
    void rechazaUnaVisitaParaHoy() {
        LocalDate hoy = MANANA.minusDays(1);
        assertThrows(ReglaNegocioException.class, () -> service.crear(solicitud(hoy, detalle(1L, 10, 0)), "cliente"));
    }

    @Test
    void rechazaMasDeTresPropiedades() {
        VisitaRequest request = solicitud(MANANA, detalle(1L, 9, 0), detalle(2L, 11, 0), detalle(3L, 13, 0), detalle(4L, 15, 0));
        assertThrows(ReglaNegocioException.class, () -> service.crear(request, "cliente"));
    }

    @Test
    void rechazaHorasFueraDeAtencion() {
        assertThrows(ReglaNegocioException.class, () -> service.crear(solicitud(MANANA, detalle(1L, 8, 0)), "cliente"));
        assertThrows(ReglaNegocioException.class, () -> service.crear(solicitud(MANANA, detalle(1L, 10, 15)), "cliente"));
    }

    @Test
    void rechazaMenosDeUnaHoraEntrePropiedades() {
        VisitaRequest request = solicitud(MANANA, detalle(1L, 10, 0), detalle(2L, 10, 30));
        assertThrows(ReglaNegocioException.class, () -> service.crear(request, "cliente"));
    }

    @Test
    void rechazaUnaPropiedadYaReservada() {
        when(propiedadConsulta.consultar(1L)).thenReturn(Optional.of(PropiedadDto.builder()
                .id(1L).nombre("Casa").activo(true).stock(0).build()));
        assertThrows(ReglaNegocioException.class, () -> service.crear(solicitud(MANANA, detalle(1L, 10, 0)), "cliente"));
    }

    @Test
    void rechazaSegundaVisitaElMismoDia() {
        when(visitaRepository.existsByIdClienteAndFechaAndEstado("cliente", MANANA, EstadoVisita.PROGRAMADA)).thenReturn(true);
        assertThrows(ReglaNegocioException.class, () -> service.crear(solicitud(MANANA, detalle(1L, 10, 0)), "cliente"));
        verify(visitaRepository, never()).save(any());
    }

    @Test
    void laVisitaDeOtroClienteNoSeExpone() {
        when(visitaRepository.findById(5L)).thenReturn(Optional.of(Visita.builder().id(5L).idCliente("otro").build()));
        assertThrows(ResourceNotFoundException.class, () -> service.cancelar(5L, "cliente"));
    }

    // --- datos de prueba ---

    private static PropiedadDto disponible(Long id) {
        return PropiedadDto.builder().id(id).nombre("Propiedad " + id).direccion("Calle 1").ciudad("Lima")
                .activo(true).stock(1).idVendedor("vendedor").build();
    }

    private static DetalleVisitaRequest detalle(Long idPropiedad, int hora, int minuto) {
        return new DetalleVisitaRequest(idPropiedad, LocalTime.of(hora, minuto));
    }

    private static VisitaRequest solicitud(LocalDate fecha, DetalleVisitaRequest... detalles) {
        VisitaRequest request = new VisitaRequest();
        request.setFecha(fecha);
        request.setDetalles(List.of(detalles));
        return request;
    }
}
