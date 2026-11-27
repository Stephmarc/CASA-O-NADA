package pe.edu.upeu.visita.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.visita.entity.EstadoVisita;
import pe.edu.upeu.visita.entity.Visita;

import java.time.LocalDate;
import java.util.List;

public interface VisitaRepository extends JpaRepository<Visita, Long> {

    List<Visita> findByIdClienteOrderByFechaDesc(String idCliente);

    // Regla: un cliente solo puede tener una visita programada por día
    boolean existsByIdClienteAndFechaAndEstado(String idCliente, LocalDate fecha, EstadoVisita estado);
}
