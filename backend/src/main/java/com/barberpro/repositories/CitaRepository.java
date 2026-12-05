package com.barberpro.repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.barberpro.entities.Cita;

public interface CitaRepository extends JpaRepository<Cita, Integer> {

    /** Citas de un barbero en una fecha, excluyendo un estado (para solapamientos). */
    List<Cita> findByBarberoIdAndFechaAndEstadoNot(Integer barberoId, LocalDate fecha, String estado);

    Page<Cita> findByBarberoIdOrderByFechaDescHoraDesc(Integer barberoId, Pageable pageable);

    Page<Cita> findByClienteIdOrderByFechaDescHoraDesc(Integer clienteId, Pageable pageable);

    Page<Cita> findAllByOrderByFechaDescHoraDesc(Pageable pageable);

    Page<Cita> findByEstadoOrderByFechaDescHoraDesc(String estado, Pageable pageable);

    /** Historial: citas de un cliente en un estado concreto (COMPLETADA). */
    Page<Cita> findByClienteIdAndEstadoOrderByFechaDescHoraDesc(Integer clienteId, String estado, Pageable pageable);

    /** Historial: citas de un barbero en un estado concreto (COMPLETADA). */
    Page<Cita> findByBarberoIdAndEstadoOrderByFechaDescHoraDesc(Integer barberoId, String estado, Pageable pageable);

    long countByEstado(String estado);

    long countByFecha(LocalDate fecha);

    /** Conteo de citas agrupadas por estado (para reportes). */
    @Query("SELECT c.estado, COUNT(c) FROM Cita c GROUP BY c.estado")
    List<Object[]> contarPorEstado();
}
