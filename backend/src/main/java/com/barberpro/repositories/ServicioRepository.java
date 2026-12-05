package com.barberpro.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.barberpro.entities.Servicio;

public interface ServicioRepository extends JpaRepository<Servicio, Integer> {

    boolean existsByNombreIgnoreCase(String nombre);

    @Query("""
            SELECT s FROM Servicio s
            WHERE :texto IS NULL OR :texto = ''
               OR LOWER(s.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
            ORDER BY s.nombre
            """)
    Page<Servicio> buscar(@Param("texto") String texto, Pageable pageable);
}
