package pe.edu.upeu.visita.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import pe.edu.upeu.visita.dto.PropiedadDto;

// Llamada síncrona a casa-propiedad-ms, ubicado por su nombre en Eureka
@FeignClient(name = "casa-propiedad-ms")
public interface PropiedadClient {

    @GetMapping("/api/v1/propiedades/{id}")
    PropiedadDto findById(@PathVariable("id") Long id);
}
