package pe.edu.upeu.propiedad.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;

/**
 * Protege descontar-stock y restaurar-stock: solo los acepta si llega la cabecera
 * X-Internal-Secret que envía casa-reserva-ms por Feign.
 */
@Component
public class InternalFilter extends OncePerRequestFilter {

    @Value("${casa.internal.secret:casa-local-internal-change-me}")
    private String secret;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (esRutaInterna(request.getRequestURI()) && !secretoValido(request.getHeader("X-Internal-Secret"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        filterChain.doFilter(request, response);
    }

    private boolean esRutaInterna(String ruta) {
        return ruta.endsWith("/descontar-stock") || ruta.endsWith("/restaurar-stock");
    }

    // MessageDigest.isEqual compara en tiempo constante (no revela cuántos caracteres coinciden)
    private boolean secretoValido(String recibido) {
        return MessageDigest.isEqual(
                secret.getBytes(StandardCharsets.UTF_8),
                Objects.toString(recibido, "").getBytes(StandardCharsets.UTF_8));
    }
}
