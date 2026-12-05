package com.barberpro.repositories;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.barberpro.entities.Pago;

public interface PagoRepository extends JpaRepository<Pago, Integer> {

    boolean existsByCitaId(Integer citaId);

    Optional<Pago> findByCitaId(Integer citaId);

    Page<Pago> findAllByOrderByFechaPagoDesc(Pageable pageable);

    Page<Pago> findByCitaBarberoIdOrderByFechaPagoDesc(Integer barberoId, Pageable pageable);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.estado = 'PAGADO'")
    BigDecimal sumIngresos();

    @Query("""
            SELECT COALESCE(SUM(p.monto), 0) FROM Pago p
            WHERE p.estado = 'PAGADO' AND p.fechaPago >= :desde AND p.fechaPago < :hasta
            """)
    BigDecimal sumIngresosEntre(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
