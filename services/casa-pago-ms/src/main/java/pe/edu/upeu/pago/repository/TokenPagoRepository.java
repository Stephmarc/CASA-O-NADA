package pe.edu.upeu.pago.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.pago.entity.TokenPago;

public interface TokenPagoRepository extends JpaRepository<TokenPago, String> {
}
