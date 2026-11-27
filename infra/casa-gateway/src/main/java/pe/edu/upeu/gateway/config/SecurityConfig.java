package pe.edu.upeu.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
public class SecurityConfig {

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            Object roles = realmAccess == null ? null : realmAccess.get("roles");
            if (!(roles instanceof Collection<?> lista)) {
                return List.<GrantedAuthority>of();
            }
            return lista.stream()
                    .map(rol -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + rol))
                    .toList();
        });
        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                     JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        http
                .cors(cors -> {})
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/propiedades/*/descontar-stock", "/api/v1/propiedades/*/restaurar-stock").denyAll()
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/propiedades/**", "/api/v1/tipos-propiedad/**").permitAll()
                        // VENDEDOR y ADMIN gestionan propiedades; solo ADMIN gestiona los tipos
                        .requestMatchers("/api/v1/tipos-propiedad/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/propiedades/**").hasAnyRole("ADMIN", "VENDEDOR")
                        // solo CLIENTE reserva, paga y tiene perfil de comprador
                        .requestMatchers("/api/v1/reservas/**", "/api/v1/clientes/me").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/v1/pagos", "/api/v1/clientes").hasRole("ADMIN")
                        // el cliente agenda visitas; el vendedor ve las visitas a sus propiedades
                        .requestMatchers("/api/v1/visitas/agenda").hasRole("VENDEDOR")
                        .requestMatchers("/api/v1/visitas/**").hasRole("CLIENTE")
                        .requestMatchers("/api/v1/pagos/**").hasRole("CLIENTE")
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                );
        return http.build();
    }
}
