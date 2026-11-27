package pe.edu.upeu.cliente.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.upeu.cliente.dto.ClienteRequest;
import pe.edu.upeu.cliente.entity.Cliente;
import pe.edu.upeu.cliente.repository.ClienteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    // El perfil siempre se busca por el sub del JWT: nadie puede pedir el perfil de otro
    public Cliente obtener(String usuarioId) {
        return clienteRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil no registrado"));
    }

    @Transactional
    public Cliente guardar(String usuarioId, ClienteRequest request) {
        validarDocumento(request);
        Cliente cliente = clienteRepository.findByUsuarioId(usuarioId).orElseGet(Cliente::new);
        cliente.setUsuarioId(usuarioId);
        cliente.setTipoDocumento(request.tipoDocumento());
        cliente.setDocumento(request.documento());
        cliente.setNombre(request.nombre());
        cliente.setCorreo(request.correo());
        cliente.setTelefono(request.telefono());
        cliente.setDireccion(request.direccion());
        return clienteRepository.save(cliente);
    }

    public void eliminar(String usuarioId) {
        clienteRepository.delete(obtener(usuarioId));
    }

    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    // DNI tiene 8 dígitos y RUC 11
    private void validarDocumento(ClienteRequest request) {
        boolean dniInvalido = request.tipoDocumento().equals("DNI") && request.documento().length() != 8;
        boolean rucInvalido = request.tipoDocumento().equals("RUC") && request.documento().length() != 11;
        if (dniInvalido || rucInvalido) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Documento incompatible con el tipo");
        }
    }
}
