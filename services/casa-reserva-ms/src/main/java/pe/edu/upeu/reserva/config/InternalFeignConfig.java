package pe.edu.upeu.reserva.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Agrega la cabecera secreta a cada llamada Feign hacia casa-propiedad-ms (descontar/restaurar stock)
@Configuration
public class InternalFeignConfig {

    @Bean
    public RequestInterceptor internalSecretInterceptor(
            @Value("${casa.internal.secret:casa-local-internal-change-me}") String secret) {
        return template -> template.header("X-Internal-Secret", secret);
    }
}
