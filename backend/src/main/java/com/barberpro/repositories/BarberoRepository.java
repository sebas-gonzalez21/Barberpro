package com.barberpro.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.barberpro.entities.Barbero;

public interface BarberoRepository extends JpaRepository<Barbero, Integer> {

    boolean existsByUsuarioId(Integer idUsuario);

    Optional<Barbero> findByUsuarioId(Integer idUsuario);

    @Query("""
            SELECT b FROM Barbero b
            JOIN b.usuario u
            WHERE :texto IS NULL OR :texto = ''
               OR LOWER(u.nombreCompleto) LIKE LOWER(CONCAT('%', :texto, '%'))
               OR LOWER(b.especialidad) LIKE LOWER(CONCAT('%', :texto, '%'))
            ORDER BY u.nombreCompleto
            """)
    Page<Barbero> buscar(@Param("texto") String texto, Pageable pageable);
}
