package pe.edu.upeu.cliente.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.cliente.service.DocumentoService;

@RestController
@RequestMapping("/api/v1/documentos")
@RequiredArgsConstructor
public class DocumentoController {

    private final DocumentoService documentoService;

    @GetMapping("/{tipo}/{numero}")
    public Object consultar(@PathVariable String tipo, @PathVariable String numero) {
        return documentoService.consultar(tipo, numero);
    }
}
