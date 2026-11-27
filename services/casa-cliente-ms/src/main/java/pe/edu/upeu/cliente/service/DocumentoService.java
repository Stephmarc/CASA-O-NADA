package pe.edu.upeu.cliente.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

// Consulta DNI (RENIEC) o RUC (SUNAT) en un proveedor externo; sin token no se inventan datos
@Service
public class DocumentoService {

    @Value("${documentos.token:}")
    private String token;

    @Value("${documentos.url:https://api.apis.net.pe/v2}")
    private String url;

    public Object consultar(String tipo, String numero) {
        String endpoint = endpointPara(tipo, numero);
        if (token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Configura DOCUMENTOS_TOKEN para consultar el proveedor RENIEC/SUNAT");
        }
        try {
            return RestClient.create(url).get()
                    .uri(endpoint + "?numero=" + numero)
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .body(Map.class);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "El proveedor de documentos no respondió");
        }
    }

    private String endpointPara(String tipo, String numero) {
        if (tipo.equals("DNI") && numero.matches("[0-9]{8}")) {
            return "/reniec/dni";
        }
        if (tipo.equals("RUC") && numero.matches("[0-9]{11}")) {
            return "/sunat/ruc";
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usa DNI de 8 dígitos o RUC de 11");
    }
}
