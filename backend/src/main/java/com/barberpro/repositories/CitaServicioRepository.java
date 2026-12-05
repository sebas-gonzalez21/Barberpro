package com.barberpro.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.barberpro.entities.CitaServicio;
import com.barberpro.entities.CitaServicioId;

public interface CitaServicioRepository extends JpaRepository<CitaServicio, CitaServicioId> {

    /** Servicios mas solicitados: nombre y cantidad de veces. */
    @Query("""
            SELECT cs.servicio.nombre, COUNT(cs)
            FROM CitaServicio cs
            GROUP BY cs.servicio.id, cs.servicio.nombre
            ORDER BY COUNT(cs) DESC
            """)
    List<Object[]> contarPorServicio();
}
