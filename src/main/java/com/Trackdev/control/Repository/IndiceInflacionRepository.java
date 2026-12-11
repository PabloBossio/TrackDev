package com.Trackdev.control.Repository;

import com.Trackdev.control.Entity.IndiceInflacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IndiceInflacionRepository extends JpaRepository<IndiceInflacion, Long> {

    Optional<IndiceInflacion> findByAnioAndMes(Integer anio, Integer mes);

    boolean existsByAnioAndMes(Integer anio, Integer mes);

    List<IndiceInflacion> findAllByOrderByAnioAscMesAsc();
}