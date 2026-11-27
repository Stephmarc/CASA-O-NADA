package pe.edu.upeu.visita.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.upeu.visita.entity.DetalleVisita;

import java.time.LocalDate;
import java.util.List;

public interface DetalleVisitaRepository extends JpaRepository<DetalleVisita, Long> {

    // Agenda del vendedor: visitas programadas desde hoy a sus propiedades, en orden de fecha y hora
    @Query("""
            SELECT d FROM DetalleVisita d JOIN FETCH d.visita v
            WHERE d.idVendedor = :idVendedor
              AND v.estado = pe.edu.upeu.visita.entity.EstadoVisita.PROGRAMADA
              AND v.fecha >= :desde
            ORDER BY v.fecha, d.hora
            """)
    List<DetalleVisita> buscarAgenda(@Param("idVendedor") String idVendedor, @Param("desde") LocalDate desde);
}
