package com.barberpro.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.barberpro.entities.DisponibilidadBarbero;

public interface DisponibilidadBarberoRepository extends JpaRepository<DisponibilidadBarbero, Integer> {

    List<DisponibilidadBarbero> findByBarberoIdOrderByDiaSemanaAscHoraInicioAsc(Integer idBarbero);

    List<DisponibilidadBarbero> findByBarberoIdAndDiaSemanaAndActivoTrueOrderByHoraInicio(
            Integer idBarbero, Integer diaSemana);
}
