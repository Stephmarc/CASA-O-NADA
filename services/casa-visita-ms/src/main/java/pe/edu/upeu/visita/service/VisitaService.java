package pe.edu.upeu.visita.service;

import pe.edu.upeu.visita.dto.AgendaResponse;
import pe.edu.upeu.visita.dto.VisitaRequest;
import pe.edu.upeu.visita.dto.VisitaResponse;

import java.util.List;

public interface VisitaService {

    VisitaResponse crear(VisitaRequest request, String idCliente);

    List<VisitaResponse> listar(String idCliente);

    VisitaResponse obtener(Long id, String idCliente);

    VisitaResponse cancelar(Long id, String idCliente);

    List<AgendaResponse> agendaDelVendedor(String idVendedor);
}
